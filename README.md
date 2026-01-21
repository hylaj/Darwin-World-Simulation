# PO_2025_PT1130_Hyla_Orlowska


# Darwin World - Symulator Ewolucji

Projekt realizowany w ramach kursu Programowanie Obiektowe. Aplikacja jest symulacją świata, w którym zwierzęta poruszają się, jedzą, rozmnażają się i umierają. Celem projektu jest obserwacja ewolucji genotypów oraz zmian populacji w czasie.

## Opis Funkcjonalności

Aplikacja umożliwia:
- **Konfigurację symulacji:** Ustalanie wymiarów mapy, energii startowej, kosztów ruchu, zasad rozmnażania itp.
- **Wizualizację:** Animacja ruchu zwierząt i wzrostu roślin w czasie rzeczywistym (JavaFX).
- **Statystyki na żywo:** Śledzenie liczby zwierząt, średniej energii, długości życia i dominujących genotypów.
- **Zapis danych:** Automatyczny eksport statystyk do plików CSV.
- **Warianty:** Obsługa różnych wariantów symulacji (np. standardowy, FOMO).
- **Zapis/Odczyt konfiguracji:** Możliwość zapisywania presetów ustawień do plików.

## Architektura i Wykorzystane Wzorce Projektowe

Poniżej znajduje się lista zastosowanych wzorców projektowych wraz z miejscem ich użycia:

### 1. Strategia (Strategy)
Wzorzec ten został użyty, aby umożliwić łatwą wymianę algorytmów bez modyfikacji kodu klas domenowych.
- **Ruch zwierząt:** Interfejs `IMoveStrategy`.
  - `BasicMoveStrategy` - standardowy ruch oparty na genach.
  - `FomoMoveStrategy` - ruch w kierunku tłumu (wariant FOMO).
  - *Gdzie:* Klasa `Animal` posiada pole `IMoveStrategy`.
- **Wzrost roślin:** Interfejs `IGrassGrowthStrategy`.
  - `JungleGrassStrategy` - preferowanie wzrostu na równiku (dżungla).
  - *Gdzie:* Klasa `DarwinMap` deleguje wzrost trawy do strategii.
- **Mutacje:** Interfejs `IMutationStrategy`.
  - `RandomMutationStrategy` - losowa zmiana genów podczas rozmnażania.
  - *Gdzie:* Klasa `Genotype` wykorzystuje strategię przy tworzeniu nowego genotypu.
- **Topologia mapy:** Interfejs `IMapTopology`.
  - `GlobeTopology` - realizuje mapę jako "kulę ziemską" (zawijanie krawędzi lewo/prawo).
  - *Gdzie:* Klasa `DarwinMap` używa topologii do sprawdzania poprawności ruchu.

### 2. Dekorator (Decorator)
Użyty do dynamicznego dodania nowej funkcjonalności do istniejącego obiektu bez zmiany jego struktury.
- **Wariant FOMO:** Klasa `FomoMoveStrategy` jest dekoratorem. "Owija" ona inną strategię ruchu (np. `BasicMoveStrategy`). Jeśli warunek FOMO jest spełniony, przejmuje sterowanie; w przeciwnym razie deleguje ruch do strategii wewnętrznej.
- *Gdzie:* `FomoMoveStrategy.java` (pole `private final IMoveStrategy wrappedStrategy`).

### 3. Obserwator (Observer)
Użyty do oddzielenia logiki symulacji od warstwy prezentacji i zapisu danych. Silnik symulacji nie wie, kto go "ogląda".
- **Aktualizacja widoku i statystyk:** Interfejs `IMapObserver`.
  - `SimulationPresenter` - odświeża mapę i wykresy w GUI.
  - `CsvStatisticsWriter` - zapisuje statystyki do pliku CSV.
- *Gdzie:* Klasa `DarwinMap` posiada listę obserwatorów i powiadamia ich metodą `mapChanged()`.

### 4. Budowniczy (Builder)
Użyty do tworzenia skomplikowanego obiektu konfiguracyjnego, który posiada wiele parametrów i wymaga walidacji spójności danych.
- **Konfiguracja:** Klasa `SimulationConfig.Builder`. Pozwala na czytelne tworzenie konfiguracji (np. `.width(100).height(100)...`) i sprawdza poprawność (np. czy koszt rozmnażania nie jest wyższy niż energia).
- *Gdzie:* Klasa `SimulationConfig` (metoda statyczna `builder()`).

### 5. Data Transfer Object (DTO) / Record
Wykorzystanie rekordów Javy do przechowywania niezmiennych danych.
- **Dane:** `Grass` (pozycja trawy), `SimulationConfig` (parametry).
- *Cel:* Zwiększenie czytelności i zapewnienie immutability (niezmienności) danych.

### 6. Model-View-Presenter (MVP)
Podział aplikacji na warstwy:
- **Model:** Logika biznesowa (`darwin.model`, `darwin.world` - np. `Animal`, `DarwinMap`, `SimulationEngine`).
- **View:** Pliki FXML (`simulation.fxml`, `menu.fxml`) definiujące wygląd.
- **Presenter:** Kontrolery JavaFX (`SimulationPresenter`, `StartMenuPresenter`) łączące model z widokiem.

## Testy Jednostkowe

* **Genetyka i Rozmnażanie (`AnimalTest`, `GenotypeTest`):**
  - Weryfikacja, czy geny są dziedziczone proporcjonalnie do energii rodziców.
  - Sprawdzenie poprawności podziału genotypu (strona silniejsza/słabsza).
  - Weryfikacja cyklu życia i bilansu energetycznego.

* **Rozwiązywanie Konfliktów (`ConflictResolverTest`):**
  - Upewnienie się, że w przypadku walki o zasoby wygrywa zwierzę zgodnie z hierarchią: **Energia > Wiek > Liczba dzieci > Losowo**.

* **Topologia Mapy (`GlobeTopologyTest`):**
  - Testowanie logicznego "zawijania" mapy na krawędziach lewej i prawej (oś X).
  - Weryfikacja blokady ruchu na biegunach (oś Y).

* **Geometria i Wektory (`Vector2dTest`, `MapDirectionTest`):**
  - Poprawność operacji na wektorach 2D (dodawanie, relacje `precedes`, konwersja na wektory jednostkowe).
  - Testowanie rotacji kierunków i ich odwracania.

* **Ekosystem i Statystyki (`JungleGrassStrategyTest`, `MapStatisticsCalculatorTest`):**
  - Statystyczna weryfikacja zasady Pareto (czy ~80% roślin faktycznie rośnie w dżungli).
  - Poprawność obliczania średnich wartości (energii, długości życia) dla populacji.

* **Walidacja Konfiguracji (`SimulationConfigTest`):**
  - Sprawdzenie, czy `Builder` poprawnie odrzuca błędne dane (np. ujemne wymiary, koszt rozmnażania wyższy niż energia startowa).

## Uruchomienie

1. Wymagania: Java 17+ oraz Gradle.
2. Sklonuj repozytorium.
3. Uruchom klasę `darwin.Main`.
