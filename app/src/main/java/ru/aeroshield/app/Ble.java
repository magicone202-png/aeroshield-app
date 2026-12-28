package ru.aeroshield.app;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelUuid;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.UUID;

/**
 * Bluetooth LE с прибором 2 (прошивка AeroShield_ESP32C3).
 * Те же UUID, что в прошивке: прибор шлёт "12.4;1834" или "W;640", принимает A1 / A0 / T / C.
 */
@SuppressLint("MissingPermission")
public final class Ble {
    private static final String STATION_NAME = "АэроЩит";
    static final UUID SVC = UUID.fromString("6e400001-a3a0-4b6f-9c3e-0a5e00000001");
    static final UUID TX  = UUID.fromString("6e400002-a3a0-4b6f-9c3e-0a5e00000001"); // прибор -> телефон
    static final UUID RX  = UUID.fromString("6e400003-a3a0-4b6f-9c3e-0a5e00000001"); // телефон -> прибор
    static final UUID CCCD = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");

    private static Ble inst;
    public static synchronized Ble get(Context c) {
        if (inst == null) inst = new Ble(c.getApplicationContext());
        return inst;
    }

    private final Context ctx;
    private final Handler main = new Handler(Looper.getMainLooper());
    private volatile BluetoothGatt gatt;
    private volatile BluetoothGattCharacteristic rx;
    private BluetoothLeScanner scanner;
    private volatile boolean wantConnected = false;
    private int scanGeneration;
    private int retryCount;
    private final Runnable retry = () -> { if (wantConnected && gatt == null) scan(); };

    private Ble(Context c) { ctx = c; }

    private BluetoothAdapter adapter() {
        BluetoothManager m = (BluetoothManager) ctx.getSystemService(Context.BLUETOOTH_SERVICE);
        return m == null ? null : m.getAdapter();
    }

    /** Ищем прибор с нашим сервисом и сразу подключаемся к первому найденному. */
    public void scan() {
        try {
            BluetoothAdapter a = adapter();
            if (a == null) { fail("На телефоне нет Bluetooth"); return; }
            if (!a.isEnabled()) { fail("Включите Bluetooth на телефоне"); return; }
            if ("on".equals(Hub.bleState) || "link".equals(Hub.bleState) || "scan".equals(Hub.bleState)) return;
            main.removeCallbacks(retry);
            wantConnected = true;
            scanner = a.getBluetoothLeScanner();
            if (scanner == null) { fail("Bluetooth LE сейчас недоступен"); return; }
            int generation = ++scanGeneration;
            ScanFilter f = new ScanFilter.Builder().setServiceUuid(new ParcelUuid(SVC)).build();
            ScanSettings s = new ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build();
            Hub.bleState = "scan"; Hub.bleError = "";
            ScanFilter stationName = new ScanFilter.Builder().setDeviceName(STATION_NAME).build();
            scanner.startScan(Arrays.asList(f, stationName), s, scanCb);
            main.postDelayed(() -> {
                if (generation == scanGeneration && "scan".equals(Hub.bleState)) {
                    stopScan();
                    fail("BLE-прибор не найден. Проверьте, что BLE запущен на ESP32 «АэроЩит» и прибор свободен.");
                }
            }, 12000);
        } catch (SecurityException e) {
            fail("Нет разрешения на Bluetooth. Разрешите его в настройках приложения");
        } catch (Exception e) {
            fail("Ошибка Bluetooth: " + e.getMessage());
        }
    }

    private void stopScan() {
        try { if (scanner != null) scanner.stopScan(scanCb); } catch (Exception ignored) {}
    }

    private final ScanCallback scanCb = new ScanCallback() {
        @Override public void onScanResult(int type, ScanResult r) {
            if (!"scan".equals(Hub.bleState)) return;
            stopScan();
            BluetoothDevice d = r.getDevice();
            String n = r.getScanRecord() == null ? null : r.getScanRecord().getDeviceName();
            if (n == null) {
                try { n = d.getName(); } catch (SecurityException ignored) {}
            }
            Hub.bleName = n != null ? n : STATION_NAME;
            Hub.bleState = "link";
            try {
                BluetoothGatt next = d.connectGatt(ctx, false, gattCb, BluetoothDevice.TRANSPORT_LE);
                gatt = next;
                if (next == null) { fail("Android не открыл Bluetooth-соединение"); return; }
                main.postDelayed(() -> {
                    if (next == gatt && "link".equals(Hub.bleState)) {
                        connectionFailed(next, "Прибор найден, но не завершил подключение Bluetooth");
                    }
                }, 12_000);
            } catch (Exception e) { fail("Не удалось подключиться"); }
        }
        @Override public void onScanFailed(int code) { fail("Поиск не запустился (код " + code + ")"); }
    };

    private final BluetoothGattCallback gattCb = new BluetoothGattCallback() {
        @Override public void onConnectionStateChange(BluetoothGatt g, int status, int state) {
            if (g != gatt) return;
            if (state == BluetoothProfile.STATE_CONNECTED) {
                if (!g.discoverServices()) connectionFailed(g, "Не удалось запросить службы Bluetooth");
            } else if (state == BluetoothProfile.STATE_DISCONNECTED) {
                clearReadings();
                rx = null;
                try { g.close(); } catch (Exception ignored) {}
                if (gatt == g) gatt = null;
                Hub.bleState = "off";
                // связь пропала сама — пробуем вернуть через 3 секунды
                scheduleRetry();
            }
        }

        @Override public void onServicesDiscovered(BluetoothGatt g, int status) {
            if (g != gatt) return;
            BluetoothGattService s = g.getService(SVC);
            if (status != BluetoothGatt.GATT_SUCCESS || s == null) {
                connectionFailed(g, "У устройства нет BLE-службы АэроЩит-ГО");
                return;
            }
            BluetoothGattCharacteristic tx = s.getCharacteristic(TX);
            BluetoothGattCharacteristic commands = s.getCharacteristic(RX);
            rx = commands != null && (commands.getProperties() &
                    BluetoothGattCharacteristic.PROPERTY_WRITE) != 0 ? commands : null;
            BluetoothGattDescriptor d = tx == null ? null : tx.getDescriptor(CCCD);
            if (d == null || !g.setCharacteristicNotification(tx, true)) {
                connectionFailed(g, "Прибор не поддерживает уведомления с показаниями");
                return;
            }
            d.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
            if (!g.writeDescriptor(d)) connectionFailed(g, "Не удалось подписаться на показания прибора");
        }

        @Override public void onDescriptorWrite(BluetoothGatt g, BluetoothGattDescriptor d, int status) {
            if (g != gatt || !CCCD.equals(d.getUuid())) return;
            if (status != BluetoothGatt.GATT_SUCCESS) {
                connectionFailed(g, "Прибор отклонил подписку на показания");
                return;
            }
            retryCount = 0;
            main.removeCallbacks(retry);
            Hub.bleState = "on";
            Hub.bleError = "";
            if (Hub.alarmOn && Hub.ack != 1) main.postDelayed(() -> {
                if (g == gatt && Hub.alarmOn && Hub.ack != 1) send("A1");
            }, 800);
        }

        @Override public void onCharacteristicChanged(BluetoothGatt g, BluetoothGattCharacteristic c) {
            if (g != gatt || !TX.equals(c.getUuid())) return;
            byte[] v = c.getValue();
            if (v == null) return;
            String t = new String(v, StandardCharsets.UTF_8).trim();
            if (Hub.telemetry.accept(t, android.os.SystemClock.elapsedRealtime())) return;
            if (t.equals("W") || t.startsWith("W;")) {
                Hub.co = -1;
                Hub.warm = true;
                Hub.coAt = System.currentTimeMillis();
                return;
            }
            try {
                String p = t.split(";")[0];
                double value = Double.parseDouble(p);
                if (!Double.isFinite(value) || value < 0) return;
                Hub.co = value;
                Hub.warm = false;
                Hub.coAt = System.currentTimeMillis();
            } catch (Exception ignored) {}
        }
    };

    static synchronized boolean supportsCommands() {
        return inst != null && "on".equals(Hub.bleState) && inst.rx != null;
    }

    /** Команда прибору 2: A1 — сирена, A0 — отбой, T — проверка сирены, C — калибровка. */
    public void send(String cmd) {
        BluetoothGatt g = gatt;
        BluetoothGattCharacteristic c = rx;
        if (g == null || c == null || !"on".equals(Hub.bleState)) return;
        try {
            c.setValue(cmd.getBytes(StandardCharsets.UTF_8));
            c.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT);
            g.writeCharacteristic(c);
        } catch (Exception ignored) {}
    }

    private void connectionFailed(BluetoothGatt g, String message) {
        if (g != gatt) return;
        gatt = null; rx = null;
        try { g.disconnect(); g.close(); } catch (Exception ignored) {}
        clearReadings();
        fail(message);
    }

    public void disconnect() {
        ++scanGeneration;
        wantConnected = false;
        retryCount = 0;
        main.removeCallbacks(retry);
        stopScan();
        BluetoothGatt g = gatt;
        gatt = null; rx = null;
        if (g != null) { try { g.disconnect(); g.close(); } catch (Exception ignored) {} }
        clearReadings();
        Hub.bleState = "off";
    }

    private void clearReadings() {
        Hub.telemetry.clear();
        Hub.co = -1;
        Hub.coAt = 0;
        Hub.warm = false;
    }

    private void scheduleRetry() {
        main.removeCallbacks(retry);
        if (wantConnected) main.postDelayed(retry, Math.min(30000L, 3000L * (1L + retryCount++)));
    }

    private void fail(String msg) {
        stopScan();
        Hub.bleState = "error";
        Hub.bleError = msg;
        scheduleRetry();
    }
}
