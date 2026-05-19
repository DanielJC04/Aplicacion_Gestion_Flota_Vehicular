package com.mycompany.observer;

public interface AlertaObserver {
    void update(String mensaje, String tipo); // tipo: WARNING, ERROR, INFO

    void onMantenimientoProximo(String vehiculo, int diasFaltantes);

    void onSeguroProximoAVencer(String vehiculo, int diasFaltantes);
}
