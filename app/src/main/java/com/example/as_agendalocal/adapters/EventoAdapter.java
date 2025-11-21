package com.example.as_agendalocal.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.as_agendalocal.R;
import com.example.as_agendalocal.activities.CrearEventoActivity;
import com.example.as_agendalocal.activities.DetalleEventoActivity;
import com.example.as_agendalocal.models.Evento;
import com.example.as_agendalocal.utils.SessionManager;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class EventoAdapter extends RecyclerView.Adapter<EventoAdapter.EventoViewHolder> {

    private ArrayList<Evento> listaEventos;
    private Context context;
    private SessionManager sessionManager;

    String API_URL = "https://691e0c08bb52a1db22bcdf87.mockapi.io/api/v1/eventos";

    public EventoAdapter(Context context, ArrayList<Evento> listaEventos, SessionManager sessionManager) {
        this.context = context;
        this.listaEventos = listaEventos;
        this.sessionManager = sessionManager;
    }

    @NonNull
    @Override
    public EventoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_evento_card, parent, false);
        return new EventoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventoViewHolder holder, int position) {
        Evento evento = listaEventos.get(position);
        if (evento == null) return;

        holder.tvNombreEvento.setText(evento.getNombre());

        String fechaCompleta = evento.getFecha_hora();
        if (evento.getFecha_fin() != null && !evento.getFecha_fin().isEmpty() && !evento.getFecha_fin().equals("null")) {
            fechaCompleta += " - " + evento.getFecha_fin();
        }
        holder.tvFechaEvento.setText(fechaCompleta);
        holder.tvDireccion.setText(evento.getDireccion_texto());
        holder.tvParticipantes.setText(evento.getNum_participantes() + " inscritos");

        int roleId = sessionManager.getRoleId();
        int userId = sessionManager.getUserId();

        if (roleId == 2 && evento.getId_organizador() == userId) {
            holder.imgMenuOpciones.setVisibility(View.VISIBLE);
            holder.imgMenuOpciones.setOnClickListener(v -> mostrarMenuOpciones(v, evento, position));
            holder.itemView.setOnClickListener(null);
        } else {
            holder.imgMenuOpciones.setVisibility(View.GONE);
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(context, DetalleEventoActivity.class);
                intent.putExtra("EVENTO_ID", evento.getId());
                intent.putExtra("EVENTO_NOMBRE", evento.getNombre());
                intent.putExtra("EVENTO_DESC", evento.getDescripcion());
                intent.putExtra("EVENTO_FECHA", evento.getFecha_hora());
                intent.putExtra("EVENTO_DIR", evento.getDireccion_texto());
                intent.putExtra("EVENTO_LAT", evento.getLatitud());
                intent.putExtra("EVENTO_LON", evento.getLongitud());
                intent.putExtra("EVENTO_PARTICIPANTES", evento.getNum_participantes());

                context.startActivity(intent);
            });
        }
    }

    private void mostrarMenuOpciones(View v, Evento evento, int position) {
        PopupMenu popup = new PopupMenu(context, v);
        popup.getMenuInflater().inflate(R.menu.menu_evento_organizador, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.menu_editar) {
                Intent intent = new Intent(context, CrearEventoActivity.class);
                intent.putExtra("EVENTO_ID", evento.getId());
                intent.putExtra("EVENTO_NOMBRE", evento.getNombre());
                intent.putExtra("EVENTO_DESC", evento.getDescripcion());
                intent.putExtra("EVENTO_FECHA", evento.getFecha_hora());
                intent.putExtra("EVENTO_FECHA_FIN", evento.getFecha_fin());
                intent.putExtra("EVENTO_DIR", evento.getDireccion_texto());
                intent.putExtra("EVENTO_LAT", evento.getLatitud());
                intent.putExtra("EVENTO_LON", evento.getLongitud());
                intent.putExtra("EVENTO_CAT", evento.getId_categoria());
                intent.putExtra("EVENTO_ORG", evento.getId_organizador());
                intent.putExtra("EVENTO_PARTICIPANTES", evento.getNum_participantes());

                context.startActivity(intent);
                return true;
            } else if (itemId == R.id.menu_eliminar) {
                eliminarEventoApi(evento.getId(), position);
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void eliminarEventoApi(int idEvento, int position) {
        try {
            URL url = new URL(API_URL + "/" + idEvento);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("DELETE");

            int responseCode = con.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_NO_CONTENT) {
                listaEventos.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, listaEventos.size());
                Toast.makeText(context, "Evento eliminado", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Error al eliminar: " + responseCode, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(context, "Error de red: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return listaEventos.size();
    }

    public static class EventoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombreEvento, tvFechaEvento, tvDireccion, tvParticipantes;
        ImageView imgMenuOpciones;

        public EventoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombreEvento = itemView.findViewById(R.id.tvNombreEvento);
            tvFechaEvento = itemView.findViewById(R.id.tvFechaEvento);
            tvDireccion = itemView.findViewById(R.id.tvDireccion);
            tvParticipantes = itemView.findViewById(R.id.tvParticipantes);
            imgMenuOpciones = itemView.findViewById(R.id.imgMenuOpciones);
        }
    }
}