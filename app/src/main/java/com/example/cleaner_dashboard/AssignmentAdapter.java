package com.example.cleaner_dashboard;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;
import java.util.Locale;

public class AssignmentAdapter extends RecyclerView.Adapter<AssignmentAdapter.ViewHolder> {

    private List<Assignment> assignments;
    private String cleanerId;
    private String cleanerName;
    private String cleanerPhone;
    private Context context;

    public AssignmentAdapter(Context context, List<Assignment> assignments, String cleanerId, String cleanerName, String cleanerPhone) {
        this.context = context;
        this.assignments = assignments;
        this.cleanerId = cleanerId;
        this.cleanerName = cleanerName;
        this.cleanerPhone = cleanerPhone;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_assignment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Assignment assignment = assignments.get(position);

        // Set basic information
        holder.tvCustomerName.setText(assignment.getCustomerName());
        holder.tvCustomerPhone.setText(assignment.getCustomerPhone());
        holder.tvAddress.setText(assignment.getAddress());
        holder.tvServiceType.setText(assignment.getServiceType());
        holder.tvDateTime.setText(String.format("%s at %s", assignment.getBookingDate(), assignment.getTimeSlot()));
        holder.tvStatus.setText(assignment.getStatus().toUpperCase());

        // Show notes if available
        if (assignment.getNotes() != null && !assignment.getNotes().isEmpty()) {
            holder.tvNotes.setText(assignment.getNotes());
            holder.tvNotes.setVisibility(View.VISIBLE);
        } else {
            holder.tvNotes.setVisibility(View.GONE);
        }

        // Handle button visibility based on status
        updateButtonVisibility(holder, assignment.getStatus());

        // Set button click listeners
        holder.btnAccept.setOnClickListener(v -> acceptAssignment(assignment, holder.getAdapterPosition()));
        holder.btnReject.setOnClickListener(v -> rejectAssignment(assignment, holder.getAdapterPosition()));
        holder.btnComplete.setOnClickListener(v -> completeAssignment(assignment, holder.getAdapterPosition()));
        holder.btnViewLocation.setOnClickListener(v -> viewCustomerLocation(assignment.getAddress()));
        holder.btnCallCustomer.setOnClickListener(v -> callCustomer(assignment.getCustomerPhone()));
    }

    private void callCustomer(String customerPhone) {
        if(customerPhone == null || customerPhone.trim().isEmpty()){
            Toast.makeText(context, "Phone NUmber is not Available ", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel: "+customerPhone));

        if(intent.resolveActivity(context.getPackageManager()) != null){
            context.startActivity(intent);
        }
        else {
            Toast.makeText(context,"No app available to make calls", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateButtonVisibility(ViewHolder holder, String status) {
        // Reset all buttons
        holder.btnAccept.setVisibility(View.GONE);
        holder.btnReject.setVisibility(View.GONE);
        holder.btnComplete.setVisibility(View.GONE);
        holder.btnViewLocation.setVisibility(View.GONE);
        holder.btnCallCustomer.setVisibility(View.GONE);

        switch (status.toLowerCase()) {
            case "assigned":
                holder.btnAccept.setVisibility(View.VISIBLE);
                holder.btnReject.setVisibility(View.VISIBLE);
                break;
            case "accepted":
                holder.btnComplete.setVisibility(View.VISIBLE);
                holder.btnViewLocation.setVisibility(View.VISIBLE);
                holder.btnCallCustomer.setVisibility(View.VISIBLE);
                break;
            case "completed":
                // No buttons for completed assignments
                break;
        }
    }

    private void acceptAssignment(Assignment assignment, int position) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("cleaner_assignments")
                .child(cleanerId)
                .child(assignment.getBookingId());

        // Update status and add accepted timestamp
        ref.child("status").setValue("accepted");
        ref.child("acceptedTimestamp").setValue(System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> {
                    // Send email to customer
                    sendCustomerEmail(assignment, "accepted");
                    Toast.makeText(context, "Assignment accepted successfully", Toast.LENGTH_SHORT).show();
                    notifyItemChanged(position);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to accept assignment", Toast.LENGTH_SHORT).show();
                });
    }

    private void rejectAssignment(Assignment assignment, int position) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("cleaner_assignments")
                .child(cleanerId)
                .child(assignment.getBookingId());

        ref.removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Assignment rejected", Toast.LENGTH_SHORT).show();
                    assignments.remove(position);
                    notifyItemRemoved(position);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to reject assignment", Toast.LENGTH_SHORT).show();
                });
    }

    private void completeAssignment(Assignment assignment, int position) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("cleaner_assignments")
                .child(cleanerId)
                .child(assignment.getBookingId());

        // Update status and add completed timestamp
        ref.child("status").setValue("completed");
        ref.child("completedTimestamp").setValue(System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Assignment marked as completed", Toast.LENGTH_SHORT).show();
                    notifyItemChanged(position);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to complete assignment", Toast.LENGTH_SHORT).show();
                });
    }

    private void viewCustomerLocation(String address) {
        // Create URI for Google Maps
        String uri = String.format(Locale.ENGLISH, "geo:0,0?q=%s", Uri.encode(address));
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        intent.setPackage("com.google.android.apps.maps");

        if (intent.resolveActivity(context.getPackageManager()) != null) {
            context.startActivity(intent);
        } else {
            // Fallback if Google Maps is not installed
            uri = String.format(Locale.ENGLISH, "https://maps.google.com/?q=%s", Uri.encode(address));
            intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            context.startActivity(intent);
        }
    }

    private void sendCustomerEmail(Assignment assignment, String action) {
        // You'll need to add customerEmail to your Assignment class
        String customerEmail = assignment.getCustomerEmail();

        if (customerEmail == null || customerEmail.isEmpty()) {
            Log.e("EmailSender", "Customer email is null or empty");
            return;
        }

        String subject = "Cleaner Assigned - Your Booking Confirmation";
        String emailContent = String.format(
                "Dear %s,\n\nGreat news! Your cleaner has been assigned for your booking scheduled on %s at %s.\n\n" +
                        "Cleaner Details:\nName: %s\nPhone: %s\n\n" +
                        "Service Details:\nService: %s\nDate: %s\nTime: %s\nAddress: %s\n\n" +
                        "Your cleaner will contact you before the appointment. Thank you for choosing Cleanify!",
                assignment.getCustomerName(),
                assignment.getBookingDate(),
                assignment.getTimeSlot(),
                cleanerName,
                cleanerPhone,
                assignment.getServiceType(),
                assignment.getBookingDate(),
                assignment.getTimeSlot(),
                assignment.getAddress()
        );

        EmailSender emailSender = new EmailSender(customerEmail, subject, emailContent,
                new EmailSender.EmailCallback() {
                    @Override
                    public void onEmailSent(boolean success) {
                        if (success) {
                            Log.d("EmailSender", "Email sent successfully to " + customerEmail);
                            // You can show a toast or update UI if needed
                            if (context != null) {
                                Toast.makeText(context, "Confirmation email sent to customer", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Log.e("EmailSender", "Failed to send email to " + customerEmail);
                            if (context != null) {
                                Toast.makeText(context, "Failed to send email", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                });

        emailSender.execute();
    }

    public void updateList(List<Assignment> newAssignments) {
        this.assignments = newAssignments;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return assignments.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCustomerName, tvCustomerPhone, tvAddress, tvServiceType, tvDateTime, tvStatus, tvNotes;
        Button btnAccept, btnReject, btnComplete, btnViewLocation, btnCallCustomer;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvCustomerPhone = itemView.findViewById(R.id.tvCustomerPhone);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvServiceType = itemView.findViewById(R.id.tvServiceType);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvNotes = itemView.findViewById(R.id.tvNotes);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnReject = itemView.findViewById(R.id.btnReject);
            btnComplete = itemView.findViewById(R.id.btnComplete);
            btnViewLocation = itemView.findViewById(R.id.btnViewLocation);
            btnCallCustomer = itemView.findViewById(R.id.btnCallCustomer);
        }
    }
}