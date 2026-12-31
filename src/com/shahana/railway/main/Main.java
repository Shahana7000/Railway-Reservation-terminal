package com.shahana.railway.main;

import com.shahana.railway.config.ApplicationConfig;

public class Main {

    public static void main(String[] args) {
        ApplicationConfig config = new ApplicationConfig();

        if (!config.getDataLoader().loadAll()) {
            config.getDataInitializer().initialize();
        }

        config.getMainMenu().start();
        config.getDataLoader().saveAll();
    }
}
