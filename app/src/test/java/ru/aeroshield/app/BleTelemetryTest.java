package ru.aeroshield.app;
import org.junit.Test;
import static org.junit.Assert.*;
public class BleTelemetryTest {
 @Test public void expiresAndClearsMeasurements() {
   BleTelemetry t=new BleTelemetry();
   assertTrue(t.accept("S;0.012",1000));
   assertTrue(t.accept("P;12.4;20",2000));
   assertTrue(t.accept("F;1;0;68",3000));
   assertEquals(0.012,(Double)t.latest(4000)[0],0);
   assertEquals(12.4,(Double)t.latest(4000)[1],0);
   assertEquals("открыт",t.latest(4000)[3]);
   assertEquals(68,t.latest(4000)[5]);
   assertNull(t.latest(16000)[0]);
   assertNotNull(t.latest(16000)[1]);
   t.clear();
   for(Object value:t.latest(17000)) assertNull(value);
 }
 @Test public void invalidPacketsDoNotOverwriteLastMeasurement() {
   BleTelemetry t=new BleTelemetry();
   t.accept("P;5;10",1000);
   t.accept("P;7;NaN",2000);
   assertEquals(5.0,(Double)t.latest(2001)[1],0);
   assertEquals(10.0,(Double)t.latest(2001)[2],0);
   assertFalse(t.accept("W",2001));
   t.accept("F;1;0;101",2001);
   assertNull(t.latest(2001)[5]);
 }
}
