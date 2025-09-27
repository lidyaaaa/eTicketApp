package com.example.eticketapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.text.NumberFormat;
import java.util.Locale;

public class PesawatAdapter extends RecyclerView.Adapter<PesawatAdapter.ViewHolder> {

    private List<PesawatModel> pesawatList;
    private OnItemClickListener listener;

    public PesawatAdapter(List<PesawatModel> pesawatList, OnItemClickListener listener){
        this.pesawatList = pesawatList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pesawat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position){
        PesawatModel p = pesawatList.get(position);

        // Set data to views
        holder.tvMaskapai.setText(p.getMaskapai());
        holder.tvAsal.setText(p.getAsal());
        holder.tvTujuan.setText(p.getTujuan());
        holder.tvTanggal.setText(p.getTanggal());
        holder.tvJam.setText(p.getJam());

        // Format harga dengan separator
        String formattedHarga = "Rp " + NumberFormat.getNumberInstance(Locale.US).format(p.getHarga());
        holder.tvHarga.setText(formattedHarga);

        // Set click listeners
        holder.btnView.setOnClickListener(v -> listener.onViewClick(position));
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(position));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(position));
        holder.btnBook.setOnClickListener(v -> listener.onBookClick(position));
    }

    @Override
    public int getItemCount() {
        return pesawatList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMaskapai, tvAsal, tvTujuan, tvTanggal, tvJam, tvHarga;
        Button btnView, btnEdit, btnDelete, btnBook;

        public ViewHolder(@NonNull View itemView){
            super(itemView);

            // Initialize views berdasarkan ID yang baru
            tvMaskapai = itemView.findViewById(R.id.tvMaskapai);
            tvAsal = itemView.findViewById(R.id.tvAsal);
            tvTujuan = itemView.findViewById(R.id.tvTujuan);
            tvTanggal = itemView.findViewById(R.id.tvTanggal);
            tvJam = itemView.findViewById(R.id.tvJam);
            tvHarga = itemView.findViewById(R.id.tvHarga);

            btnView = itemView.findViewById(R.id.btnView);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnBook = itemView.findViewById(R.id.btnBook);
        }
    }

    // Update data method
    public void updateData(List<PesawatModel> newPesawatList) {
        this.pesawatList = newPesawatList;
        notifyDataSetChanged();
    }
}