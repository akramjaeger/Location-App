package akram.hassainia.bestposition;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PositionAdapter extends RecyclerView.Adapter<PositionAdapter.PositionViewHolder> {

    public interface OnPositionActionListener {
        void onShowOnMap(Position position);

        void onEdit(Position position);

        void onDelete(Position position);

        void onFavoriteToggle(Position position);
    }

    private List<Position> positions = new ArrayList<>();
    private Set<Integer> favoriteIds = new HashSet<>();
    private final OnPositionActionListener listener;

    public PositionAdapter(OnPositionActionListener listener) {
        this.listener = listener;
    }

    public void setPositions(List<Position> newPositions, Set<Integer> newFavoriteIds) {
        positions = newPositions;
        favoriteIds = newFavoriteIds;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PositionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_position, parent, false);
        return new PositionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PositionViewHolder holder, int position) {
        Position item = positions.get(position);
        holder.tvPseudo.setText(item.pseudo);
        holder.tvNumero.setText(item.numero);
        holder.tvCoords.setText("Lat: " + item.latitude + "  •  Lon: " + item.longitude);

        boolean favorite = favoriteIds.contains(item.idposition);
        holder.tvFavorite.setText(favorite ? "★" : "☆");
        holder.tvFavorite.setTextColor(Color.parseColor(favorite ? "#E8A317" : "#9AA5A0"));

        holder.itemView.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            if (adapterPosition != RecyclerView.NO_POSITION && listener != null) {
                listener.onShowOnMap(positions.get(adapterPosition));
            }
        });
        holder.btnItemMap.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            if (adapterPosition != RecyclerView.NO_POSITION && listener != null) {
                listener.onShowOnMap(positions.get(adapterPosition));
            }
        });
        holder.btnItemEdit.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            if (adapterPosition != RecyclerView.NO_POSITION && listener != null) {
                listener.onEdit(positions.get(adapterPosition));
            }
        });
        holder.btnItemDelete.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            if (adapterPosition != RecyclerView.NO_POSITION && listener != null) {
                listener.onDelete(positions.get(adapterPosition));
            }
        });
        holder.tvFavorite.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            if (adapterPosition != RecyclerView.NO_POSITION && listener != null) {
                listener.onFavoriteToggle(positions.get(adapterPosition));
            }
        });
    }

    @Override
    public int getItemCount() {
        return positions.size();
    }

    static class PositionViewHolder extends RecyclerView.ViewHolder {
        final TextView tvPseudo;
        final TextView tvNumero;
        final TextView tvCoords;
        final TextView tvFavorite;
        final Button btnItemMap;
        final Button btnItemEdit;
        final Button btnItemDelete;

        PositionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPseudo = itemView.findViewById(R.id.tvPseudo);
            tvNumero = itemView.findViewById(R.id.tvNumero);
            tvCoords = itemView.findViewById(R.id.tvCoords);
            tvFavorite = itemView.findViewById(R.id.tvFavorite);
            btnItemMap = itemView.findViewById(R.id.btnItemMap);
            btnItemEdit = itemView.findViewById(R.id.btnItemEdit);
            btnItemDelete = itemView.findViewById(R.id.btnItemDelete);
        }
    }
}
