package tec;


/**
 * Implémentation d'un bus avec un nombre fixe de places assises et debout.
 */
public class Autobus implements Bus, Transport {

  private jaugeNaturel placesAssises;
  private jaugeNaturel placesDebout;
  private Passager[] passagers;
  private int numeroArret;

  public Autobus(int nbPlacesAssises, int nbPlacesDebout) {
   

    this.placesAssises = new jaugeNaturel(0, nbPlacesAssises, 0);
    this.placesDebout  = new jaugeNaturel(0, nbPlacesDebout, 0);
    this.passagers=new Passager[nbPlacesAssises + nbPlacesDebout];
    this.numeroArret=0;
    
  }

  /* ====== outils internes ====== */

  private int indicePassager(Passager p) {
    for (int i = 0; i < passagers.length; i++) {
      if (passagers[i] == p) return i;
    }
    return -1;
  }

  private int indiceLibre() {
    for (int i = 0; i < passagers.length; i++) {
      if (passagers[i] == null) return i;
    }
    return -1;
  }

  private void ajouterPassager(Passager p) {
    int i = indiceLibre();
    if (i == -1) {
      throw new IllegalStateException("Bus plein");
    }
    passagers[i] = p;
  }

  private void enleverPassager(Passager p) {
    int i = indicePassager(p);
    if (i != -1) {
      passagers[i] = null;
    }
  }

  /* ====== Bus ====== */

  @Override
  public boolean aPlaceAssise() {
    return !placesAssises.estRouge();
  }

  @Override
  public boolean aPlaceDebout() {
    return !placesDebout.estRouge();
  }

  @Override
  public void demanderPlaceAssise(Passager p) {
    if (p.estDehors() && aPlaceAssise()) {
      ajouterPassager(p);
      placesAssises.incrementer();
      p.accepterPlaceAssise();
    }
  }

  @Override
  public void demanderPlaceDebout(Passager p) {
    if (p.estDehors() && aPlaceDebout()) {
      ajouterPassager(p);
      placesDebout.incrementer();
      p.accepterPlaceDebout();
    }
  }

  @Override
  public void demanderChangerEnDebout(Passager p) {
    if (indicePassager(p) != -1 && p.estAssis() && aPlaceDebout()) {
      placesAssises.decrementer();
      placesDebout.incrementer();
      p.accepterPlaceDebout();
    }
  }

  @Override
  public void demanderChangerEnAssis(Passager p) {
    if (indicePassager(p) != -1 && p.estDebout() && aPlaceAssise()) {
      placesDebout.decrementer();
      placesAssises.incrementer();
      p.accepterPlaceAssise();
    }
  }

  @Override
  public void demanderSortie(Passager p) {
    if (indicePassager(p) != -1 && !p.estDehors()) {
      if (p.estAssis()) {
        placesAssises.decrementer();
      } else if (p.estDebout()) {
        placesDebout.decrementer();
      }
      enleverPassager(p);
      p.accepterSortie();
    }
  }

  /* ====== Transport ====== */

  @Override
  public void allerArretSuivant() throws UsagerInvalideException {
    numeroArret++;

    for (int i = 0; i < passagers.length; i++) {
      Passager p = passagers[i];
      if (p != null) {
        p.nouvelArret(this, numeroArret);
      }
    }
  }

  /* ====== toString (pour Simple.deboguerEtat) ====== */

  // 🔴 Pour que le résultat ressemble à :
  // [arret:1, assis:0, debout:0]
  // il faut pouvoir récupérer la valeur de chaque jauge.
  // Je te propose d'ajouter une méthode valeur() dans jaugeNaturel.

  public int getNumeroArret() {
    return numeroArret;
  }

  @Override
  public String toString() {
    return "[arret:" + numeroArret
        + ", assis:" + getNbAssis()
        + ", debout:" + getNbDebout() + "]";
  }

 
}
