package ie.tus.firesim.simulation;

public final class Weather {

    private final double windSpeed, temperature, humidity, rainfall;
    private final WindDir windDir;

    public Weather(double windSpeed, double temperature, double humidity, double rainfall, WindDir windDir) throws
            IllegalArgumentException {
        if (humidity < 0 || rainfall < 0 || windDir == null || humidity > 100) {
            throw new IllegalArgumentException("Invalid weather creation variables");
        }
        this.windSpeed = windSpeed;
        this.temperature = temperature;
        this.humidity = humidity;
        this.rainfall = rainfall;
        this.windDir = windDir;
    }

     double getWindSpeed() {
        return windSpeed;
    }
     double getTemperature() {
        return temperature;
    }
     double getHumidity() {
        return humidity;
    }
     double getRainfall() {
        return rainfall;
    }
     WindDir getWindDir() {
        return windDir;
    }

    //primitive type patterns in switch, Java 27 preview (JEP 532)
    public String getWindLabel() {
        return switch(this.windSpeed) {
          case double speed when speed < 1  -> "Calm";
          case double speed when speed < 50 -> "Breeze";
          case double speed when speed < 89 -> "Gale";
          case double speed                 -> "Storm";   //anything above 89 is classed as a storm
        };
    }

}
