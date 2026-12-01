# Personal Expense Tracker (Lab 2)

*Name:* Atoator-Addingi Kentiter Ruby
*Matric number:* U23CP1003
*N:* 1003

## Personalized parameters
| Parameter | Formula | Value |
|---|---|---|
| K (default date range) | 1 + (N mod 6) | *2 months* |
| D (date picker default) | 1 + (N mod 28) | *24 days before today* |
| W (undo window) | 3 + (N mod 6) | *4 seconds* |

## Where each value appears in the code
- *K:* DEFAULT_RANGE_MONTHS in ui/ExpenseViewModel.kt
- *D:* DEFAULT_DATE_DAYS_AGO in ui/DateUtils.kt
- *W:* UNDO_WINDOW_SECONDS in ui/AppNavHost.kt

## Screenshots
*Default date-range filter (last 2 months)*
![Date range](screenshots/date-range.png)

*Date picker default (24 days ago)*
![Date picker](screenshots/date-picker.png)

*Undo snackbar (4 seconds)*
![Undo snackbar](screenshots/undo-snackbar.png)

## About
An offline expense tracker built with Kotlin, Jetpack Compose, Room, ViewModel and StateFlow.
It supports add, edit, delete, category filtering, a monthly total, date-range filtering, a date picker and undo delete.