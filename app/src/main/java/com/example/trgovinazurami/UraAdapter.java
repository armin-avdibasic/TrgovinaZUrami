package com.example.trgovinazurami;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class UraAdapter
        extends RecyclerView.Adapter<UraAdapter.UraViewHolder> {

    private final List<Ura> ure;
    private final OnUraClickListener listener;

    // S tem vmesnikom MainActivity izve, na katero uro smo kliknili
    public interface OnUraClickListener {
        void onUraClick(Ura ura);
    }

    public UraAdapter(List<Ura> ure,
                      OnUraClickListener listener) {
        this.ure = ure;
        this.listener = listener;
    }

    // Ustvari izgled ene vrstice iz item_ura.xml
    @NonNull
    @Override
    public UraViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ura, parent, false);

        return new UraViewHolder(view);
    }

    // V vrstico vstavi podatke ustrezne ure
    @Override
    public void onBindViewHolder(
            @NonNull UraViewHolder holder, int position) {

        Ura ura = ure.get(position);

        holder.txtIme.setText(ura.getIme());
        holder.txtOpis.setText(ura.getOpis());
        holder.txtCena.setText(holder.itemView.getContext()
                .getString(R.string.cena, ura.getCena()));

        holder.itemView.setOnClickListener(v ->
                listener.onUraClick(ura));
    }

    // Pove, koliko ur je na seznamu
    @Override
    public int getItemCount() {
        return ure.size();
    }

    static class UraViewHolder extends RecyclerView.ViewHolder {
        final TextView txtIme;
        final TextView txtOpis;
        final TextView txtCena;

        UraViewHolder(@NonNull View itemView) {
            super(itemView);
            txtIme = itemView.findViewById(R.id.txtIme);
            txtOpis = itemView.findViewById(R.id.txtOpis);
            txtCena = itemView.findViewById(R.id.txtCena);
        }
    }
}
