# Module Design System, implémente [Constance](https://zeroheight.com/450105621/p/15e156-constance)

**Règle d'utilisation et de maintenance Android**

Les composants définis dans le module design-system sont à utilisés en priorité par rapport aux composants de material3 de compose.

En conséquence, pour les couleurs, on utilise uniquement


* com.intermarche.moninter.ui.designsystem.foundations.ItmColors , et toute utilisation de  androidx.compose.ui.graphics.Color.* est banie.
* com.intermarche.moninter.ui.designsystem.foundations.TextContent** , et toute utilisation de  androidx.compose.material3.Text est banie
* Itm**Button et toute utilisation des Button de androidx.compose.material3 est banie (Button, OutlinedButton, IconButton, ...)

## Implémentation de composants complexes

Le module design-system est l'implémentation en Compose du Design System Constance. Il reprend la nomencalture et l'organisation en foundation, atomes, molécules, organismes du design système.

Cependant, on peut être amené à réutiliser des vues complexes dans l'application Intermarché, qui ne serait pas défini dans Constance. Ces vus sont a placer dans le module app, dans le package com.intermarche.moninter.ui.shared