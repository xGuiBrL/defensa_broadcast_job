package com.example.defensa_broadcast_job;

import android.app.job.JobParameters;
import android.app.job.JobService;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class JobNotificacion extends JobService {
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    public boolean onStartJob(JobParameters params) {
        executorService.execute(() -> {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Log.e("JobNotificacionStatus", "Tarea interrumpida");
            }

            new Handler(Looper.getMainLooper()).post(() ->
                    Toast.makeText(JobNotificacion.this, "Notificación por cambio de Wi-Fi", Toast.LENGTH_SHORT).show()
            );

            jobFinished(params, false);
        });
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        executorService.shutdownNow();
        return false;
    }
}
