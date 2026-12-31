package akram.hassainia.bestposition;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ContactViewHolder> {

    public interface OnContactClickListener {
        void onSendSms(PhoneContact contact);
    }

    private List<PhoneContact> contacts = new ArrayList<>();
    private final OnContactClickListener listener;

    public ContactAdapter(OnContactClickListener listener) {
        this.listener = listener;
    }

    public void setContacts(List<PhoneContact> newContacts) {
        contacts = newContacts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        PhoneContact item = contacts.get(position);
        holder.tvContactPseudo.setText(item.name);
        holder.tvContactNumero.setText(item.number);

        holder.btnContactSms.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            if (adapterPosition != RecyclerView.NO_POSITION && listener != null) {
                listener.onSendSms(contacts.get(adapterPosition));
            }
        });
        holder.itemView.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            if (adapterPosition != RecyclerView.NO_POSITION && listener != null) {
                listener.onSendSms(contacts.get(adapterPosition));
            }
        });
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }

    static class ContactViewHolder extends RecyclerView.ViewHolder {
        final TextView tvContactPseudo;
        final TextView tvContactNumero;
        final Button btnContactSms;

        ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            tvContactPseudo = itemView.findViewById(R.id.tvContactPseudo);
            tvContactNumero = itemView.findViewById(R.id.tvContactNumero);
            btnContactSms = itemView.findViewById(R.id.btnContactSms);
        }
    }
}
