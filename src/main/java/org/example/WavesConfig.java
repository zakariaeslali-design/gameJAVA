package org.example;

import java.util.ArrayList;
import java.util.List;

public class WavesConfig {
    public List<Wave> waves = new ArrayList<>();

    public static class Wave {
        public String type = "BASIQUE";
        public int count = 1;
        public double interval = 2.0;
    }
}