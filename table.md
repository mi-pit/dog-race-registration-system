## Návrh testovacích případů

### 1. Test přihlášení uživatele

* **Cíl**: Ověřit, že se uživatel může úspěšně přihlásit platným jménem a že neplatné jméno zobrazí chybové hlášení.
* **Postup**:

    1. Spusťte aplikaci.
    2. Klikněte na "Přihlásit se".
    3. Zadejte existující jméno uživatele (např. „Admin“) → očekáváme úspěšné přihlášení.
    4. Zadejte neexistující jméno (např. „asdfgh“) → očekáváme zobrazení chybového dialogu.
* **Očekávaný výsledek**:

    * Přihlášení existujícího uživatele → hlavní okno je zpřístupněno.
    * Neexistující uživatel → zobrazení `Alert` s chybou.

---

### 2. Test přidání psa

* **Cíl**: Ověřit, že uživatel může přidat nového psa a že se zobrazí v seznamu.
* **Postup**:

    1. Přihlaste se jako platný uživatel.
    2. Otevřete dialog pro přidání psa.
    3. Vyplňte jméno, rasu, datum narození atd.
    4. Potvrďte formulář.
* **Očekávaný výsledek**: Nový pes se zobrazí v tabulce, jeho data jsou správně vyplněná.

---

### 3. Test odstranění uživatele (bez oprávnění)

* **Cíl**: Ověřit, že běžný uživatel nemůže smazat jiného uživatele nebo psa, který mu nepatří.
* **Postup**:

    1. Přihlaste se jako běžný uživatel.
    2. Vyberte psa, kterého nevlastníte.
    3. Pokuste se ho smazat.
* **Očekávaný výsledek**: Operace by měla být zablokována (tlačítko zakázáno, nebo hláška o nedostatečných právech).

---

## Klasifikace chyb

| Typ chyby           | Popis                                                                     |
|---------------------|---------------------------------------------------------------------------|
| **Funkční chyba**   | Aplikace nedělá to, co má – např. neuloží záznam, nebo se nezobrazí data. |
| **UI chyba**        | Špatné zobrazení, chybějící text, neaktivní tlačítka apod.                |
| **Validace vstupu** | Aplikace přijímá neplatný vstup bez varování.                             |
| **Chyba oprávnění** | Běžný uživatel provede akci vyhrazenou pro admina.                        |
| **Výjimka/crash**   | Neošetřená chyba, aplikace spadne nebo zamrzne.                           |

---

## Formulář pro zaznamenání testů

### Test Case Formulář

| Číslo Testu | Název testu              | Krok za krokem | Očekávaný výsledek       | Výsledek testu | Poznámky |
|-------------|--------------------------|----------------|--------------------------|----------------|----------|
| 1           | Přihlášení uživatele     | \[Popis výše]  | Přihlášení / Chyba       | ✅ / ❌          |          |
| 2           | Přidání psa              | \[Popis výše]  | Pes se zobrazí v tabulce | ✅ / ❌          |          |
| 3           | Odstranění bez oprávnění | \[Popis výše]  | Akce zablokována         | ✅ / ❌          |          |

---

## Statistika vyhodnocení testování

| Kategorie chyby | Počet výskytů | Procento z celku |
|-----------------|---------------|------------------|
| Funkční chyby   | 0             | 0 %              |
| UI chyby        | 1             | 1 %              |
| Validace vstupu | 0             | 0 %              |
| Chyby oprávnění | 0             | 0 %              |
| Výjimky/crashe  | 0             | 0 %              |
| **Celkem**      | 1             | 100 %            |
