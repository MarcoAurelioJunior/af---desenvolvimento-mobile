package com.example.projeto_aula;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ConsultaClimaAdapter extends RecyclerView.Adapter<ConsultaClimaAdapter.ViewHolder> {

    private List<ConsultaClima> consultas;

    public interface OnItemClickListener {
        void onItemClick(ConsultaClima consulta);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(ConsultaClima consulta, int position);
    }

    private OnItemClickListener clickListener;
    private OnItemLongClickListener longClickListener;

    public ConsultaClimaAdapter(List<ConsultaClima> consultas) {
        this.consultas = consultas;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.longClickListener = listener;
    }

    @NonNull
    @Override
    public ConsultaClimaAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.item_clima, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ConsultaClimaAdapter.ViewHolder holder, int position) {
        ConsultaClima consulta = consultas.get(position);

        holder.txtCidadeItem.setText("Cidade: " + consulta.getCidade());
        holder.txtDataItem.setText("Data: " + consulta.getDataHora());

        holder.txtClimaItem.setText(
                "Temp: " + consulta.getTemperatura() + " °C | " +
                        "Sensação: " + consulta.getSensacao() + " °C"
        );

        holder.txtCondicaoItem.setText(
                "Condição: " + consulta.getCondicao() +
                        " | Vento: " + consulta.getVento() + " km/h"
        );

        holder.txtLocalizacaoItem.setText(
                "Lat: " + consulta.getLatitude() +
                        " | Lon: " + consulta.getLongitude()
        );

        holder.txtObservacaoItem.setText("Obs: " + consulta.getObservacao());

        Boolean favorito = consulta.getFavorito();
        holder.txtFavoritoItem.setText(
                favorito != null && favorito ? "⭐ Favorito" : "Não favorito"
        );

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onItemClick(consulta);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onItemLongClick(consulta, holder.getAdapterPosition());
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return consultas.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtCidadeItem;
        TextView txtDataItem;
        TextView txtClimaItem;
        TextView txtCondicaoItem;
        TextView txtLocalizacaoItem;
        TextView txtObservacaoItem;
        TextView txtFavoritoItem;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtCidadeItem = itemView.findViewById(R.id.txtCidadeItem);
            txtDataItem = itemView.findViewById(R.id.txtDataItem);
            txtClimaItem = itemView.findViewById(R.id.txtClimaItem);
            txtCondicaoItem = itemView.findViewById(R.id.txtCondicaoItem);
            txtLocalizacaoItem = itemView.findViewById(R.id.txtLocalizacaoItem);
            txtObservacaoItem = itemView.findViewById(R.id.txtObservacaoItem);
            txtFavoritoItem = itemView.findViewById(R.id.txtFavoritoItem);
        }
    }
}