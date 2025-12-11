package com.example.exaccapp.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.exaccapp.R;
import com.example.exaccapp.model.Accident;

public class AccidentListAdapter extends ListAdapter<Accident, AccidentListAdapter.AccidentViewHolder> {

    private OnItemClickListener listener;

    public AccidentListAdapter(@NonNull DiffUtil.ItemCallback<Accident> diffCallback) {
        super(diffCallback);
    }

    @NonNull
    @Override
    public AccidentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.recyclerview_item, parent, false);
        return new AccidentViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull AccidentViewHolder holder, int position) {
        Accident current = getItem(position);
        holder.bind(current);
    }

    class AccidentViewHolder extends RecyclerView.ViewHolder {
        private final TextView textViewNombre;
        private final TextView textViewCedula;
        private final TextView textViewFecha;
        private final Button buttonEdit;
        private final Button buttonDelete;

        private AccidentViewHolder(View itemView) {
            super(itemView);
            textViewNombre = itemView.findViewById(R.id.textViewNombre);
            textViewCedula = itemView.findViewById(R.id.textViewCedula);
            textViewFecha = itemView.findViewById(R.id.textViewFecha);
            buttonEdit = itemView.findViewById(R.id.button_edit);
            buttonDelete = itemView.findViewById(R.id.button_delete);

            buttonEdit.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onEditClick(getItem(position));
                }
            });

            buttonDelete.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onDeleteClick(getItem(position));
                }
            });
        }

        public void bind(Accident accident) {
            textViewNombre.setText(accident.getNombreCompletoFuncionario());
            textViewCedula.setText(accident.getCedula());
            textViewFecha.setText(accident.getFechaAccidente());
        }
    }

    public interface OnItemClickListener {
        void onEditClick(Accident accident);
        void onDeleteClick(Accident accident);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public static class AccidentDiff extends DiffUtil.ItemCallback<Accident> {

        @Override
        public boolean areItemsTheSame(@NonNull Accident oldItem, @NonNull Accident newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Accident oldItem, @NonNull Accident newItem) {
            return oldItem.getNombreCompletoFuncionario().equals(newItem.getNombreCompletoFuncionario()) &&
                    oldItem.getCedula().equals(newItem.getCedula()) &&
                    oldItem.getFechaAccidente().equals(newItem.getFechaAccidente());
        }
    }
}
