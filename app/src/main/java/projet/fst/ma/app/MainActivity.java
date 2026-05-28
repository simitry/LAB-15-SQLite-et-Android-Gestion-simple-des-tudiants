package projet.fst.ma.app;

import android.os.Bundle;
import android.app.Activity;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

import projet.fst.ma.app.classes.Etudiant;
import projet.fst.ma.app.service.EtudiantService;

/*
 * Couche présentation.
 * --------------------
 * Cette Activity contient l'interface Ajouter / Chercher / Supprimer.
 * Elle lance aussi un test Logcat une seule fois si la base est vide.
 */
public class MainActivity extends Activity {

    private EditText nom;
    private EditText prenom;
    private EditText id;

    private TextView res;
    private TextView list;

    private EtudiantService es;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        es = new EtudiantService(this);

        bindViews();
        seedForLogcatIfDatabaseIsEmpty();
        refreshListPreview();
        wireButtons();
    }

    private void bindViews() {
        nom = findViewById(R.id.nom);
        prenom = findViewById(R.id.prenom);
        id = findViewById(R.id.id);

        res = findViewById(R.id.res);
        list = findViewById(R.id.list);
    }

    private void wireButtons() {
        Button add = findViewById(R.id.bn);
        Button rechercher = findViewById(R.id.load);
        Button supprimer = findViewById(R.id.delete);

        add.setOnClickListener(v -> addStudent());
        rechercher.setOnClickListener(v -> searchStudent());
        supprimer.setOnClickListener(v -> deleteStudent());
    }

    private void addStudent() {
        String n = nom.getText().toString().trim();
        String p = prenom.getText().toString().trim();

        if (TextUtils.isEmpty(n) || TextUtils.isEmpty(p)) {
            toast("Nom et prénom obligatoires");
            return;
        }

        long newId = es.create(new Etudiant(n, p));
        clearNameFields();
        refreshListPreview();
        logAllStudents("after-add");

        toast("Étudiant ajouté avec id = " + newId);
    }

    private void searchStudent() {
        Integer requestedId = readIdFromInput();
        if (requestedId == null) {
            return;
        }

        Etudiant e = es.findById(requestedId);
        if (e == null) {
            res.setText("");
            toast("Étudiant introuvable");
            return;
        }

        res.setText(e.getNom() + " " + e.getPrenom());
    }

    private void deleteStudent() {
        Integer requestedId = readIdFromInput();
        if (requestedId == null) {
            return;
        }

        Etudiant e = es.findById(requestedId);
        if (e == null) {
            toast("Aucun étudiant à supprimer");
            return;
        }

        es.delete(e);
        res.setText("");
        id.setText("");
        refreshListPreview();
        logAllStudents("after-delete");
        toast("Étudiant supprimé");
    }

    private Integer readIdFromInput() {
        String txt = id.getText().toString().trim();
        if (TextUtils.isEmpty(txt)) {
            toast("Saisir un id");
            return null;
        }

        try {
            return Integer.parseInt(txt);
        } catch (NumberFormatException exception) {
            toast("Id invalide");
            return null;
        }
    }

    private void clearNameFields() {
        nom.setText("");
        prenom.setText("");
    }

    private void refreshListPreview() {
        List<Etudiant> students = es.findAll();

        if (students.isEmpty()) {
            list.setText("Liste vide");
            return;
        }

        StringBuilder builder = new StringBuilder("Étudiants enregistrés :\n");
        for (Etudiant e : students) {
            builder.append(e.displayLine()).append('\n');
        }

        list.setText(builder.toString().trim());
    }

    private void seedForLogcatIfDatabaseIsEmpty() {
        /*
         * Version test Logcat intégrée proprement :
         * on ne remplit la base qu'une seule fois, sinon les ids explosent à chaque relance.
         */
        if (!es.isEmpty()) {
            return;
        }

        es.create(new Etudiant("ALAMI", "ALI"));
        es.create(new Etudiant("RAMI", "AMAL"));
        es.create(new Etudiant("SAFI", "MHMED"));
        es.create(new Etudiant("SELAOUI", "REDA"));
        es.create(new Etudiant("ALAMI", "WAFA"));

        logAllStudents("before-delete");

        Etudiant third = es.findById(3);
        if (third != null) {
            es.delete(third);
        }

        Log.d("delete", "Après suppression");
        logAllStudents("after-seed-delete");
    }

    private void logAllStudents(String label) {
        for (Etudiant e : es.findAll()) {
            Log.d(label + " " + e.getId(), e.getNom() + " " + e.getPrenom());
        }
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
