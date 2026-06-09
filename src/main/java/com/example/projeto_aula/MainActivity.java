package com.example.projeto_aula;

import android.Manifest;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_LOCATION = 100;

    private FusedLocationProviderClient fusedLocationClient;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private TextView txtLatitude;
    private TextView txtLongitude;
    private TextView txtTemperatura;
    private TextView txtSensacao;
    private TextView txtCondicao;
    private TextView txtVento;
    private TextView txtCidade;

    private EditText edtObservacao;
    private CheckBox chkFavorito;
    private Button btnBuscarLocalizacao;
    private Button btnSalvar;

    private RecyclerView rvHistorico;
    private ConsultaClimaAdapter adapter;
    private List<ConsultaClima> consultas = new ArrayList<>();

    private double latitudeAtual;
    private double longitudeAtual;

    private String cidadeAtual = "";
    private String temperaturaAtual = "";
    private String sensacaoAtual = "";
    private String condicaoAtual = "";
    private String ventoAtual = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        txtLatitude = findViewById(R.id.txtLatitude);
        txtLongitude = findViewById(R.id.txtLongitude);
        txtTemperatura = findViewById(R.id.txtTemperatura);
        txtSensacao = findViewById(R.id.txtSensacao);
        txtCondicao = findViewById(R.id.txtCondicao);
        txtVento = findViewById(R.id.txtVento);
        txtCidade = findViewById(R.id.txtCidade);

        edtObservacao = findViewById(R.id.edtObservacao);
        chkFavorito = findViewById(R.id.chkFavorito);
        btnBuscarLocalizacao = findViewById(R.id.btnBuscarLocalizacao);
        btnSalvar = findViewById(R.id.btnSalvar);

        rvHistorico = findViewById(R.id.rvHistorico);
        rvHistorico.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ConsultaClimaAdapter(consultas);
        rvHistorico.setAdapter(adapter);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        btnBuscarLocalizacao.setOnClickListener(v -> verificarPermissaoLocalizacao());
        btnSalvar.setOnClickListener(v -> salvarConsultaFirebase());

        adapter.setOnItemClickListener(consulta -> abrirEdicaoObservacao(consulta));

        adapter.setOnItemLongClickListener((consulta, position) -> confirmarExclusao(consulta));

        carregarConsultasFirebase();
    }

    private void verificarPermissaoLocalizacao() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_LOCATION
            );

        } else {
            buscarLocalizacao();
        }
    }

    private void buscarLocalizacao() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        latitudeAtual = location.getLatitude();
                        longitudeAtual = location.getLongitude();

                        txtLatitude.setText("Latitude: " + latitudeAtual);
                        txtLongitude.setText("Longitude: " + longitudeAtual);

                        buscarCidade(latitudeAtual, longitudeAtual);
                        buscarClima(latitudeAtual, longitudeAtual);

                    } else {
                        Toast.makeText(
                                this,
                                "Não foi possível obter a localização. Ative o GPS.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(
                        this,
                        "Erro ao buscar localização: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
    }

    private void buscarCidade(double latitude, double longitude) {
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> enderecos = geocoder.getFromLocation(latitude, longitude, 1);

            if (enderecos != null && !enderecos.isEmpty()) {
                Address endereco = enderecos.get(0);

                String cidade = endereco.getLocality();
                String estado = endereco.getAdminArea();

                cidadeAtual = cidade != null ? cidade : "Cidade não encontrada";

                if (estado != null) {
                    cidadeAtual += " - " + estado;
                }

                txtCidade.setText("Cidade: " + cidadeAtual);
            } else {
                cidadeAtual = "Cidade não encontrada";
                txtCidade.setText("Cidade: " + cidadeAtual);
            }

        } catch (Exception e) {
            cidadeAtual = "Erro ao buscar cidade";
            txtCidade.setText("Cidade: " + cidadeAtual);
        }
    }

    private void buscarClima(double latitude, double longitude) {
        new Thread(() -> {
            try {
                String enderecoApi =
                        "https://api.open-meteo.com/v1/forecast" +
                                "?latitude=" + latitude +
                                "&longitude=" + longitude +
                                "&current=temperature_2m,apparent_temperature,weather_code,wind_speed_10m";

                URL url = new URL(enderecoApi);
                HttpURLConnection conexao = (HttpURLConnection) url.openConnection();
                conexao.setRequestMethod("GET");

                if (conexao.getResponseCode() != 200) {
                    throw new RuntimeException("Erro HTTP: " + conexao.getResponseCode());
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conexao.getInputStream())
                );

                String linha;
                StringBuilder resposta = new StringBuilder();

                while ((linha = reader.readLine()) != null) {
                    resposta.append(linha);
                }

                reader.close();

                JSONObject json = new JSONObject(resposta.toString());
                JSONObject current = json.getJSONObject("current");

                temperaturaAtual = current.getString("temperature_2m");
                sensacaoAtual = current.getString("apparent_temperature");
                ventoAtual = current.getString("wind_speed_10m");

                int codigoTempo = current.getInt("weather_code");
                condicaoAtual = traduzirCondicaoTempo(codigoTempo);

                runOnUiThread(() -> {
                    txtTemperatura.setText("Temperatura: " + temperaturaAtual + " °C");
                    txtSensacao.setText("Sensação térmica: " + sensacaoAtual + " °C");
                    txtCondicao.setText("Condição do tempo: " + condicaoAtual);
                    txtVento.setText("Velocidade do vento: " + ventoAtual + " km/h");

                    Toast.makeText(this, "Clima consultado com sucesso!", Toast.LENGTH_SHORT).show();
                });

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(
                        this,
                        "Erro ao consultar API de clima: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
            }
        }).start();
    }

    private String traduzirCondicaoTempo(int codigo) {
        if (codigo == 0) return "Céu limpo";
        if (codigo == 1 || codigo == 2 || codigo == 3) return "Parcialmente nublado";
        if (codigo == 45 || codigo == 48) return "Neblina";
        if (codigo >= 51 && codigo <= 67) return "Chuva";
        if (codigo >= 71 && codigo <= 77) return "Neve";
        if (codigo >= 80 && codigo <= 82) return "Pancadas de chuva";
        if (codigo >= 95 && codigo <= 99) return "Tempestade";

        return "Condição desconhecida";
    }

    private void salvarConsultaFirebase() {
        if (temperaturaAtual.isEmpty()) {
            Toast.makeText(this, "Consulte o clima antes de salvar.", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Você precisa estar logado para salvar.", Toast.LENGTH_SHORT).show();
            return;
        }

        String observacao = edtObservacao.getText().toString();
        boolean favorito = chkFavorito.isChecked();

        String dataHora = new SimpleDateFormat(
                "dd/MM/yyyy HH:mm",
                Locale.getDefault()
        ).format(new Date());

        ConsultaClima consulta = new ConsultaClima(
                null,
                user.getUid(),
                dataHora,
                cidadeAtual,
                latitudeAtual,
                longitudeAtual,
                temperaturaAtual,
                sensacaoAtual,
                condicaoAtual,
                ventoAtual,
                observacao,
                favorito
        );

        db.collection("consultas_clima")
                .add(consulta)
                .addOnSuccessListener(documentReference -> {
                    consulta.setId(documentReference.getId());

                    Toast.makeText(this, "Consulta salva no Firebase!", Toast.LENGTH_SHORT).show();

                    edtObservacao.setText("");
                    chkFavorito.setChecked(false);

                    carregarConsultasFirebase();
                })
                .addOnFailureListener(e -> Toast.makeText(
                        this,
                        "Erro ao salvar: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
    }

    private void carregarConsultasFirebase() {
        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Faça login para carregar o histórico.", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("consultas_clima")
                .whereEqualTo("uid", user.getUid())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    consultas.clear();

                    queryDocumentSnapshots.forEach(doc -> {
                        ConsultaClima consulta = doc.toObject(ConsultaClima.class);
                        consulta.setId(doc.getId());
                        consultas.add(consulta);
                    });

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Toast.makeText(
                        this,
                        "Erro ao carregar histórico: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
    }

    private void abrirEdicaoObservacao(ConsultaClima consulta) {
        EditText edtNovaObs = new EditText(this);
        edtNovaObs.setText(consulta.getObservacao());
        edtNovaObs.setHint("Nova observação");

        new AlertDialog.Builder(this)
                .setTitle("Editar observação")
                .setMessage("Consulta de " + consulta.getCidade())
                .setView(edtNovaObs)
                .setPositiveButton("Salvar", (dialog, which) -> {
                    String novaObservacao = edtNovaObs.getText().toString();

                    db.collection("consultas_clima")
                            .document(consulta.getId())
                            .update("observacao", novaObservacao)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Observação atualizada!", Toast.LENGTH_SHORT).show();
                                carregarConsultasFirebase();
                            })
                            .addOnFailureListener(e -> Toast.makeText(
                                    this,
                                    "Erro ao atualizar: " + e.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show());
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmarExclusao(ConsultaClima consulta) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir consulta")
                .setMessage("Deseja excluir esta consulta?")
                .setPositiveButton("Excluir", (dialog, which) -> deletarConsulta(consulta))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void deletarConsulta(ConsultaClima consulta) {
        db.collection("consultas_clima")
                .document(consulta.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Consulta excluída!", Toast.LENGTH_SHORT).show();
                    carregarConsultasFirebase();
                })
                .addOnFailureListener(e -> Toast.makeText(
                        this,
                        "Erro ao excluir: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_LOCATION) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                buscarLocalizacao();
            } else {
                Toast.makeText(
                        this,
                        "Permissão de localização negada.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }
}