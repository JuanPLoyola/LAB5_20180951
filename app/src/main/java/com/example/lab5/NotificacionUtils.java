package com.example.lab5;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.lab5.entity.Servicio;

public class NotificacionUtils {

    public static void crearCanal(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            String id = "canal_servicios";
            String nombre = "Notificaciones de servicios";
            String descripcion = "Canal para recordar pagos de servicios";

            NotificationChannel channel = new NotificationChannel(id, nombre, NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription(descripcion);

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    public static void mostrarNotificacion(Context context, Servicio servicio) {
        String canalId = "canal_servicios";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, canalId)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("Servicio vencido")
                .setContentText(servicio.getNombre() + " venció el " + servicio.getFechaVencimiento())
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }

}

