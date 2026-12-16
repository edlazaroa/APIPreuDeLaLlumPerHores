package com.example.apipreudelallumperhores;

import java.util.List;

public class PrecioResponse {
    public List<Included> included;

    public static class Included {
        public String type;
        public Attributes attributes;
    }
    public static class Attributes {
        public List<Valor> values;
    }
    public static class Valor {
        public double value;      // €/MWh
        public double percentage;
        public String datetime;   // 2026-12-16T13:00:00.000+01:00
    }
}
