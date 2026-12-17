package ie.tus.firesim.simulation.terrain;

import ie.tus.firesim.simulation.Weather;
//[T2] a sealed interface
public sealed interface Flammable permits Forest, Grassland, Urban {


    double getSpreadChance();
    //[T2] default interface method
    default double getWeatherAdjustedSpreadChance(Weather weather, double windAlignment) {
        double baseChance = this.getSpreadChance() / 100;

        double weatherModifier = getWeatherModifier(weather, windAlignment);

        return Flammable.toProbability(baseChance * weatherModifier);

    }
    //[T2] a private interface helper method
    private double getWeatherModifier(Weather weather, double windAlignment) {
        // Multiply base chance by weather modifiers
        // Humidity and rainfall reduce
        double humidityMod = 1 - weather.getHumidity()/100;

        double rainfallMod = 1 - Math.min(weather.getRainfall()/50, 1);
        // temperature increases
        double tempMod = 1 - ((15 - weather.getTemperature())/100);

        double windStrength = Math.min(weather.getWindSpeed() / 60, 1.0);

        double windMod = 1 + windAlignment * windStrength;
        return humidityMod * rainfallMod * tempMod * windMod;
    }

    //[T2] static interface method
    static double toProbability(double value) {
        return Math.clamp(value, 0.0, 1.0);
    }
}
