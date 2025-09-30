package com.example.defensa_broadcast_job;

import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.NetworkInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class BroadcastDinamicoActivity extends AppCompatActivity {
    private static final int JOB_ID = 1;
    TextView tvEstado;
    ImageView ivWifi;
    ImageView ivWifiOff;
    TextView tvJob;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        tvEstado = findViewById(R.id.tvEstado);
        ivWifi = findViewById(R.id.ivWifi);
        ivWifiOff = findViewById(R.id.ivWifiOff);
        tvJob = findViewById(R.id.tvJob);
    }

    private BroadcastReceiver networkReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            final String action = intent.getAction();
            String mensaje = "";

            if (WifiManager.WIFI_STATE_CHANGED_ACTION.equals(action)) {
                int state = intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_UNKNOWN);

                if (state == WifiManager.WIFI_STATE_ENABLED) {
                    mensaje = getString(R.string.wifi_on);
                    tvEstado.setText(mensaje);
                    ivWifi.setVisibility(View.VISIBLE);
                    ivWifiOff.setVisibility(View.INVISIBLE);

                } else if (state == WifiManager.WIFI_STATE_DISABLED) {
                    mensaje = getString(R.string.wifi_off);
                    tvEstado.setText(mensaje);
                    ivWifiOff.setVisibility(View.VISIBLE);
                    ivWifi.setVisibility(View.INVISIBLE);
                }
            }

            if (WifiManager.NETWORK_STATE_CHANGED_ACTION.equals(action)) {
                NetworkInfo networkInfo = intent.getParcelableExtra(WifiManager.EXTRA_NETWORK_INFO);
                if (networkInfo != null && networkInfo.isConnected()) {
                    mensaje = getString(R.string.wifi_conectado);
                    tvEstado.setText(mensaje);
                    ivWifi.setVisibility(View.VISIBLE);
                    ivWifiOff.setVisibility(View.INVISIBLE);
                }
            }
            
            Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show();
            JobInfo jobInfo = getJobInfo(BroadcastDinamicoActivity.this);
            JobScheduler scheduler = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);

            if (!mensaje.isEmpty()) {
                Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show();
            }

            if(scheduler != null){
                scheduler.cancel(JOB_ID);

                int result = scheduler.schedule(jobInfo);
                if (result == JobScheduler.RESULT_SUCCESS){
                    Toast.makeText(context, "Job programado por cambio de Wi-Fi", Toast.LENGTH_SHORT).show();
                    tvJob.setText("Job programado por cambio de Wi-Fi");
                } else{
                    Toast.makeText(context, "Fallo al programar el job en el servicio", Toast.LENGTH_SHORT).show();
                    tvJob.setText("Fallo al programar el job en el servicio");
                }
            }
        }
    };

    private static JobInfo getJobInfo(BroadcastDinamicoActivity broadcastDinamicoActivity){
        ComponentName componentName = new ComponentName(broadcastDinamicoActivity, JobNotificacion.class);

        return new JobInfo.Builder(JOB_ID, componentName)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setMinimumLatency(2000)
                .setOverrideDeadline(5000)
                .setPersisted(false)
                .build();
    }

    @Override
    protected void onStart(){
        super.onStart();
        IntentFilter filter = new IntentFilter();
        filter.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
        filter.addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(networkReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(networkReceiver, filter);
        }
    }

    @Override
    protected void onStop(){
        super.onStop();
        unregisterReceiver(networkReceiver);
    }
}