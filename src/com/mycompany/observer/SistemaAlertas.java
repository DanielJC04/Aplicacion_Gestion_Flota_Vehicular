package com.mycompany.observer;

import java.util.ArrayList;
import java.util.List;

public class SistemaAlertas {
    private static SistemaAlertas instance;
    private List<AlertaObserver> observers;

    private SistemaAlertas() {
        this.observers = new ArrayList<>();
    }

    public static SistemaAlertas getInstance() {
        if (instance == null) {
            instance = new SistemaAlertas();
        }
        return instance;
    }

    public void subscribe(AlertaObserver observer) {
        observers.add(observer);
    }

    public void unsubscribe(AlertaObserver observer) {
        observers.remove(observer);
    }

    public void notifyAll(String mensaje, String tipo) {
        for (AlertaObserver observer : observers) {
            observer.update(mensaje, tipo);
        }
    }

    public void notifyMantenimientoProximo(String vehiculo, int diasFaltantes) {
        for (AlertaObserver observer : observers) {
            observer.onMantenimientoProximo(vehiculo, diasFaltantes);
        }
    }

    public void notifySeguroProximoAVencer(String vehiculo, int diasFaltantes) {
        for (AlertaObserver observer : observers) {
            observer.onSeguroProximoAVencer(vehiculo, diasFaltantes);
        }
    }
}
