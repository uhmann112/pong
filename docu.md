# Pong Spiel — Technische Dokumentation

## Übersicht

Eine klassische Pong-Implementierung in Java Swing, mit zwei Schlägern, einem Ball und zwei unterschiedlichen KI-Verhaltensweisen. Der Spieler steuert den linken Schläger per Tastatur, während der rechte Schläger von einer KI gesteuert wird, die zwischen zwei Schwierigkeitsgraden wechseln kann.

---

## Architektur

Das Spiel besteht aus vier Quelldateien:

| Datei | Zweck |
|-------|-------|
| `Main.java` | Programmeinstiegspunkt; initialisiert das Spielfenster und macht alles uebersichtlicher |
| `GamePanel.java` | Kernspielelogik, Rendering und Eingabeverarbeitung des Spielers. |
| `Ai.java` | Künstliche Intelligenz für den Gegnerschläger |
| `Player.java` | Leere Platzhalter-Klasse (vermutlich für zukünftige Umstrukturierung vorgesehen) |

---

## Main.java

Der Einstiegspunkt macht genau eine Sache: Er richtet ein `JFrame`-Fenster ein und platziert das `GamePanel` darin. Ein `JFrame` ist im Grunde ein Fenster mit Titelzeile, Schließen-Button und der Fähigkeit, UI-Komponenten aufzunehmen. Das Panel wird mit einer anfänglichen Ballgeschwindigkeit von `4` instanziiert, in den Frame gepackt und auf dem Bildschirm zentriert. Eine absichtliche `while(true)`-Schleife folgt — offiziell um das Programm am Laufen zu halten, wobei anzumerken ist, dass die eigentliche Spielschleife in `GamePanel` über einen Swing-`Timer` lebt.

---

## GamePanel.java

Hier passiert das Meiste. `GamePanel` erweitert `JPanel` (eine Zeichenfläche) und implementiert `KeyListener` (für Tastatureingaben).

### Konstanten

```java
private final int WIDTH = 700;
private final int HEIGHT = 400;
```

Das Spiel rendert mit 700×400 Pixeln. Die schwarze Leere des Raums, wenn man so will.

### Zustandsvariablen

Das Spiel verwaltet Positionen für:
- **Spielerschläger** (`playerY`) — gesteuert mit W/S-Tasten
- **KI-Schläger** (`aiY`) — gesteuert von der KI
- **Ball** (`ballX`, `ballY`) — bewegt sich jeden Frame
- **Ballabmessungen** (`rad = 20`) — ja, der Ball ist quadratisch. Fragen Sie nicht.

### Initialisierung

```java
new Timer(16, e -> updateGame()).start();
```

Ein `Timer` feuert alle 16 Millisekunden (~60 FPS) und ruft `updateGame()` auf. Das ist der Herzschlag der Spielschleife.

### Die Spielschleife — `updateGame()`

Jeder Frame:

1. **Bewege den Spielerschläger** basierend auf der Eingabe (`moveP()`)
2. **Bewege den KI-Schläger** basierend auf dem aktuellen Modus (`movement()` oder `advancedMovement()`)
3. **Erzeuge Hitboxen** mit `Rectangle`-Objekten für Ball und beide Schläger
4. **Prüfe Kollisionen** — wenn der Ball einen Schläger überlappt, umkehren und Punktestand erhöhen
5. **Bewege den Ball** (`moveBall()`)
6. **Rendere** (`repaint()`)

### Eingabeverarbeitung

- **W** — Schläger nach oben bewegen
- **S** — Schläger nach unten bewegen
- **Leertaste** — KI-Modus zwischen einfach (1) und prädiktiv (2) umschalten

### Kollisionserkennung

Javas `Rectangle.intersects()` erledigt dies elegant. Ball, Schläger und Ball werden als Rechtecke modelliert, und wenn zwei sich überschneiden, kehrt der Ball seine horizontale Richtung um.

### Rendering — `paintComponent()`

Diese Methode zeichnet den aktuellen Spielzustand:

- **Blaues Rechteck** bei x=50 — der Schläger des Spielers
- **Rotes Rechteck** bei x=`WIDTH - 70` — der Schläger der KI
- **Weißer Kreis** — der Ball
- **Cyan-Punktestand** zentriert oben
- **Blauer und roter Punktestand** auf den jeweiligen Seiten

Der zentrierte Punktestand zeigt aktuell `score`, was bei Schläger-Treffern erhöht wird (nicht bei Toren), also ist es streng genommen ein "Trefferzähler". Die einzelnen `pScore` und `aiScore` verfolgen die tatsächlichen Tore.

---

## Ai.java

Die KI steuert den Gegnerschläger. Sie bietet zwei Betriebsmodi, und genau hier wird das Projekt interessant.

### Modus 1: Einfaches Tracking — `movement()`

```java
public int movement(int selfY, int ballY)
```

Das ist ein naiver Verfolger. Die KI vergleicht ihre Schlägermitte (ungefähr `selfY + 50`) mit der Y-Position des Balls:
- Wenn der Ball darüber ist, nach oben mit Geschwindigkeit 2
- Wenn der Ball darunter ist, nach unten mit Geschwindigkeit 2
- Sonst bleiben

Er ist vorhersehbar, besiegbar und geeignet zum Aufwärmen.

### Modus 2: Prädiktives Tracking — `advancedMovement()`

Anstatt auf die aktuelle Position des Balls zu reagieren, *prädiziert* (hehehe) die KI, wo der Ball sein wird, wenn er am Schläger ankommt.

#### Der Prädiktionsalgorithmus

```java
public int advancedMovement(int ballX, int ballY, int velX, int velY, int fieldHeight, int aiX)
```

**Schritt 1: Frühzeitiger Ausstieg**

Wenn der Ball sich von der KI wegbewegt (`velX <= 0`), wird die Mitte des Spielfelds zurückgegeben. Kein Punkt beim Prädizieren; der Ball kommt nicht.

**Schritt 2: Zeit bis zur Ankunft berechnen**

```
time = (aiX - ballX) / velX
```

Wie viele Frames bis der Ball die X-Position der KI erreicht? Das gibt uns den Zeithorizont für unsere Vorhersage.

**Schritt 3: Zukünftige Y-Position prädizieren**

```
predictedY = ballY + velY * time
```

Eine einfache lineare Extrapolation: Wo wird der Ball nach `time` Frames sein?

**Schritt 4: Wandabpraller berücksichtigen — `simulateBounces()`**

Das ist das entscheidende Stück. Der Ball prallt von den oberen und unteren Wänden ab, also wäre eine naive lineare Vorhersage für jeden Ball, der prallt, falsch. Die Methode `simulateBounces()` behandelt dies mit einem cleveren mathematischen Trick.

##### Die Abprall-Mathematik

Betrachten wir das Spielfeld als eine "Röhre" mit reflektierenden Wänden. Wenn der Ball eine Wand trifft, kehrt sich seine Y-Geschwindigkeit um. Um vorherzusagen, wo er nach Abprallern landet, behandeln wir das Feld, als wäre es gekachelt:

```
Zyklus = 2 * fieldHeight
```

Die Ballbewegung bildet ein sich wiederholendes Muster: Er geht nach unten zur Wand, prallt ab, kommt wieder hoch, trifft die Gegenwand, prallt wieder ab und wiederholt. Der Abstand, den der Ball zurücklegt, bevor seine Position sich "zurücksetzt", ist genau `2 * fieldHeight`.

**Algorithmus:**

```java
private int simulateBounces(int y, int fieldHeight) {
    int cycle = 2 * fieldHeight;
    y = y % cycle;           // In einen Zyklus einwickeln
    if (y < 0) y += cycle;   // Negative Werte behandeln
    if (y > fieldHeight)     // Wenn über der Mitte, spiegeln
        y = cycle - y;
    return y;
}
```

**Beispiel:**

Spielfeldhöhe = 400, Zyklus = 800.

- Ball bei Y = 100, legt 600 Einheiten zurück: `100 + 600 = 700`. `700 % 800 = 700`. Da `700 > 400`, geben wir `800 - 700 = 100` zurück. Der Ball endet dort, wo er nach zwei Abprallern gestartet hat.
- Ball bei Y = 350, legt 200 Einheiten zurück: `350 + 200 = 550`. `550 % 800 = 550`. Da `550 > 400`, geben wir `800 - 550 = 250` zurück. Der Ball prallt von der unteren Wand ab.

**Schritt 5: Schläger positionieren**

Der Schläger ist 100 Pixel hoch, also ist seine Mitte bei `paddleY + 50`. Damit die Mitte des Schlägers auf die vorhergesagte Ballposition trifft:

```
return predictedY + 53;
```

Das `+53` berücksichtigt den Versatz des Schlägers und den Radius des Balls. Das Ergebnis ist die Y-Koordinate, zu der sich die KI bewegen sollte.

---

## Probleme

- Der Ball wird als Kreis gerendert, aber seine Kollisionsbox ist ein Quadrat (`rad × rad`). Das funktioniert, bis es nicht mehr funktioniert.
- Der zentrierte Punktestand erhöht sich bei Schläger-Treffern, nicht bei Toren. Technisch gesehen ist es ein Trefferzähler.

---

## Steuerungsreferenz

| Taste | Aktion |
|:------|:-------|
| W | Schläger nach oben |
| S | Schläger nach unten |
| Leertaste | KI-Schwierigkeit umschalten (einfach / prädiktiv) |

---

## Erweiterung des Spiels

Mögliche Verbesserungen:
- Kollisionsbox des Balls zu kreisförmig ändern
- Trefferzähler durch punktebasiertes Scoren ersetzen
- Soundeffekte hinzufügen
- Schwierigkeitsskalierung basierend auf Punktedifferenz implementieren
- Zustand in eine richtige `Player`-Klasse refaktorieren.
