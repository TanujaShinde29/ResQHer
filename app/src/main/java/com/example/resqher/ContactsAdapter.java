package com.example.resqher;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ContactsAdapter extends RecyclerView.Adapter<ContactsAdapter.ViewHolder> {
    private List<Contact> contactList;
    private Context context;
    private OnContactClickListener listener;

    public interface OnContactClickListener {
        void onContactClicked(Contact contact);
    }

    public ContactsAdapter(Context context, List<Contact> contactList, OnContactClickListener listener) {
        this.context = context;
        this.contactList = contactList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_trusted_contact, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Contact contact = contactList.get(position);

        // Extract initials from the name
        String[] nameParts = contact.getName().split(" ");
        StringBuilder initials = new StringBuilder();
        for (String part : nameParts) {
            if (!part.isEmpty()) {
                initials.append(part.charAt(0));
            }
        }

        // Set initials to the TextView
        holder.contactInitials.setText(initials.toString().toUpperCase());

        // Set full contact name below
        holder.contactName.setText(contact.getName());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onContactClicked(contact);
            }
        });
    }

    @Override
    public int getItemCount() {
        return contactList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        View circleBackground;
        TextView contactName, contactInitials;  // Added contactInitials

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            circleBackground = itemView.findViewById(R.id.circleBackground);
            contactName = itemView.findViewById(R.id.contactName);
            contactInitials = itemView.findViewById(R.id.contactInitials);  // Initialized contactInitials
        }
    }
}
