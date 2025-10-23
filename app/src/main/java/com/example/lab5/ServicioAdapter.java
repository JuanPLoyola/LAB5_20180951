package com.example.lab5;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab5.entity.Servicio;

import java.util.List;

public class ServicioAdapter extends RecyclerView.Adapter<ServicioAdapter.ServicioViewHolder> {

    public interface ServicioListener {
        void onEditar(Servicio s);
        void onEliminar(Servicio s);
        void onPagar(Servicio s);
    }

    private List<Servicio> lista;
    private ServicioListener listener;

    public ServicioAdapter(List<Servicio> lista, ServicioListener listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ServicioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_servicio, parent, false);
        return new ServicioViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServicioViewHolder holder, int position) {
        Servicio s = lista.get(position);
        holder.txtNombre.setText(s.getNombre());
        holder.txtMonto.setText("S/ " + s.getMonto());
        holder.txtFecha.setText("Vence: " + s.getFechaVencimiento());

        holder.btnEditar.setOnClickListener(v -> listener.onEditar(s));
        holder.btnBorrar.setOnClickListener(v -> listener.onEliminar(s));
        holder.btnPagado.setOnClickListener(v -> listener.onPagar(s));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class ServicioViewHolder extends RecyclerView.ViewHolder {
        TextView txtNombre, txtMonto, txtFecha;
        Button btnEditar, btnBorrar, btnPagado;

        ServicioViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNombre = itemView.findViewById(R.id.txtNombre);
            txtMonto = itemView.findViewById(R.id.txtMonto);
            txtFecha = itemView.findViewById(R.id.txtFecha);
            btnEditar = itemView.findViewById(R.id.btnEditar);
            btnBorrar = itemView.findViewById(R.id.btnBorrar);
            btnPagado = itemView.findViewById(R.id.btnPagado);
        }
    }
}

