package ie.tus.firesim.simulation;

//[F3] [T3] Custom Immutable Type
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

     public double getWindSpeed() {
        return windSpeed;
    }
     public double getTemperature() {
        return temperature;
    }
     public double getHumidity() {
        return humidity;
    }
     public double getRainfall() {
        return rainfall;
    }
     WindDir getWindDir() {
        return windDir;
    }

    //[T9] primitive type patterns in switch, Java 27
    public String getWindLabel() {
        return switch(this.windSpeed) {
          case double speed when speed < 1  -> "Calm";
          case double speed when speed < 50 -> "Breeze";
          case double speed when speed < 89 -> "Gale";
          case double _ -> "Storm";   //anything above 88 is classed as a storm
        };
    }

    @Override
    public String toString() {
        return getWindLabel() + " (" + getWindSpeed() + "km/h) blowing to the " + getWindDir().getShortCode() +
                ", " + getTemperature() + "C, " + getHumidity() + "%, " + getRainfall() + "mm rainfall";
    }

}
