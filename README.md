# Autor
Adam Marzec (gr. lab. 7)
# Opis
Mój projekt przedstawia grę *Kółko i Krzyżyk²*. Gra jest również znana w niektórych miejscach pod nazwą *Super Kółko i Krzyżyk*. Posiada interfejs graficzny złożony z planszy przycisków 9x9 (łącznie 81), która jest podzielona na mniejsze plansze o wielkości 3x3 (tak jak zwyczajna gra w *Kółko i Krzyżyk*). Przyciski zmieniają kolor oraz tekst w zależności od stanu danego przycisku i stanu gry na danej małej planszy. Do gry potrzebne są dwie osoby.
# Instrukcja
1. Grę zawsze zaczyna gracz X, poprzez naciśnięcie dowolnego przycisku z 81 możliwych, aby postawić znak X.
2. Następnie swoją kolej ma gracz O. Musi on postawić swój znak w małym kwadracie (3x3), który znajduje się na pozycji poprzednio klikniętego przez gracza X przycisku w odniesieniu do małego kwadratu. Zatem, gdy gracz X postawi znak w **lewym górnym** rogu małej planszy, to gracz O musi postawić swój znak w **lewym górnym** rogu dużej planszy. Ułatwieniem jest podświetlenie się przycisków - dostępne do wyboru pola są koloru białego, a pozostałe - szarego. Przykład: \
<img src="./Dokumentacja_załączniki/Pierwszy_ruch.png" width=500px>\
Jak widać znak X jest położony **na środku po lewej** małej planszy, zatem gracz O może postawić swój znak tylko na małej planszy **środkowo-lewej**.
3. Gracz X ponownie stawia swój znak, jednak tym razem jest ograniczony do wyboru gracza O
4. Gdy jedna z gier na małych planszach została zakończona (występuje wygrana lub remis) - to w przypadku wskazania na to pole przez gracza, następny gracz może postawić swój znak w dowolnym dostępnym polu.\
<img src="./Dokumentacja_załączniki/Po_wskazaniu_na_zajęte_pole.png" width=500px>">
5. Gra jest kontynuowana, aż jeden z graczy uzyska linię (w pionie, w poziomie lub ukośną) na dużej planszy, przy założeniu, że po wygranej małej planszy to pole jest "jego" (zaznaczane kolorystycznie) lub gdy nie będzie już szansy, aby którykolwiek z graczy wygrał - wtedy gra jest natychmiast zakańczana z informacją o remisie.\
<img src="./Dokumentacja_załączniki/Koniec_gry.png" width=500px>
# Oznaczenia
Każdy z graczy ma swój kolor - X jest niebieski, a O - zielone. Pole zapełnione kolorem niebieskim oznacza wygraną przez gracza X, a na zielono - wygraną przez gracza O, natomiast na żółto - remis. Dodatkowo pola szare, to pola niedostępne do kliknięcia, a białe - dostępne.
# Działanie
Grafika jest obsługiwana przez typowe metody *Java* takie jak `JButton`, `JLabel` lub `JPanel`. Na początku wywołania programu tworzy się obiekt klasy głównej, który w konstruktorze buduje planszę 9x9 białych przycisków. Nadpisana metoda `void actionPerformed(ActionEvent e)` zawiera główną logikę programu, gdyż jest uruchamiana za każdym kliknięciem dowolnego przycisku. Sprawdzane jest wtedy, czy dany gracz mógł kliknąć ten przycisk - jeżeli nie, to metoda od razu kończy działanie, a program oczekuje na ponowne wywołanie metody - jeżeli gracz mógł kliknąć przycisk, to tekst przycisku jest zmieniany na znak gracza. Następnie weryfikowane jest czy gra już się zakończyła lub dalsza gra nie ma sensu, bowiem gdy żaden z graczy nie ma możliwości ułożenia swojej linii - gra się kończy natychmiast informując o remisie.\
\
Druga klasa występująca to programie to `Point`, której zmienne to `x` i `y`. Ma również metody zwracające obiekt klasy `Point` o współrzędnych względnych do położenia planszy małej na dużej lub położenia przycisku na małej planszy.\
\
W klasie głównej zmienne to
* `Point lastPoint` - przechowuje miejsce poprawnego kliknięcia ostatniego przycisku
* `State finishedBoard[3][3]` - używa typu zmiennej `State`, czyli zmiennej `enum` zawierającej 4 możliwości `UNFINISHED`, `WON_X`, `WON_O`, `DRAW`. Na początku tablica jest wypełniona wartościami `UNFINISHED`.
* `boolean allowAnywhere` - przechowuje czy gracz może kliknąć w dowolnym dostępnym polu

Kod zawiera liczne komentarze, dzięki czemu łatwo jest zauważyć od czego jest dana metoda czy też fragment kodu.
