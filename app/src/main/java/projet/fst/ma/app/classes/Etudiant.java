package projet.fst.ma.app.classes;

/*
 * Couche métier.
 * --------------
 * Cette classe ne connaît ni SQLite, ni Activity, ni interface graphique.
 * Elle décrit seulement ce qu'est un étudiant dans notre mini application.
 */
public class Etudiant {
    private int id;
    private String nom;
    private String prenom;

    public Etudiant(String nom, String prenom) {
        this.nom = nom;
        this.prenom = prenom;
    }

    public Etudiant() {
        // Constructeur vide utile quand on reconstruit l'objet depuis un Cursor SQLite.
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String displayLine() {
        return id + " - " + nom + " " + prenom;
    }
}
