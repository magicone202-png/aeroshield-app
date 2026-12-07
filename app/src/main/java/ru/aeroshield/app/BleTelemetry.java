package ru.aeroshield.app;

/** Timestamped messages from the apartment controller. SO2 is in mg/m³; PM is in µg/m³. */
final class BleTelemetry {
    private static final long MAX_AGE_MS = 15_000;
    private double so2, pm25, pm10;
    private String valve, filter;
    private int resource;
    private long gasAt, dustAt, devicesAt;

    synchronized boolean accept(String line, long now) {
        String[] parts = line.split(";", -1);
        try {
            switch (parts[0]) {
                case "S":
                    if (parts.length != 2) return true;
                    so2 = measurement(parts[1]);
                    gasAt = now;
                    return true;
                case "P":
                    if (parts.length != 3) return true;
                    double fine = measurement(parts[1]);
                    double coarse = measurement(parts[2]);
                    pm25 = fine;
                    pm10 = coarse;
                    dustAt = now;
                    return true;
                case "F":
                    if (parts.length != 4) return true;
                    String nextValve = switchValue(parts[1], "открыт", "закрыт");
                    String nextFilter = switchValue(parts[2], "работает", "выключен");
                    int nextResource = Integer.parseInt(parts[3]);
                    if (nextResource < 0 || nextResource > 100) return true;
                    valve = nextValve;
                    filter = nextFilter;
                    resource = nextResource;
                    devicesAt = now;
                    return true;
                default:
                    return false;
            }
        } catch (IllegalArgumentException ignored) {
            return true;
        }
    }

    private static double measurement(String value) {
        double n = Double.parseDouble(value);
        if (!Double.isFinite(n) || n < 0) throw new IllegalArgumentException("Invalid measurement");
        return n;
    }

    private static String switchValue(String value, String on, String off) {
        if ("1".equals(value)) return on;
        if ("0".equals(value)) return off;
        throw new IllegalArgumentException("Invalid switch value");
    }

    synchronized Object[] latest(long now) {
        return new Object[]{fresh(gasAt, now) ? so2 : null,
                fresh(dustAt, now) ? pm25 : null, fresh(dustAt, now) ? pm10 : null,
                fresh(devicesAt, now) ? valve : null, fresh(devicesAt, now) ? filter : null,
                fresh(devicesAt, now) ? resource : null};
    }

    synchronized void clear() {
        gasAt = dustAt = devicesAt = 0;
    }

    private static boolean fresh(long at, long now) {
        return at > 0 && now >= at && now - at < MAX_AGE_MS;
    }
}
