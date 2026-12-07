package ie.tus.firesim.simulation;

public final class Weather {

    private final double WindSpeed, temperature, humidity, rainfall;
    private final WindDir windDir;

    public Weather(double windSpeed, double temperature, double humidity, double rainfall, WindDir windDir) {
        this.WindSpeed = windSpeed;
        this.temperature = temperature;
        this.humidity = humidity;
        this.rainfall = rainfall;
        this.windDir = windDir;
    }

     double getWindSpeed() {
        return WindSpeed;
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

}
