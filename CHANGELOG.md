# Changelog

## 1.0.1 (Forge 1.21.1)

- **El JAR vuelve a llevar el código del mod**: el fichero de la 1.0.0 se publicó sin ninguna clase Java y no funcionaba.
- `build.gradle`: `compileJava` depende ahora de `processResources`. Las dos tareas escriben en la misma carpeta y, en el orden contrario, se borraban las clases ya compiladas.
- Sin cambios de comportamiento. `build` verificado (195 clases en el JAR); sin probar en juego.

## 1.0.0 (Forge 1.21.1)

- Primera versión estable para Forge 1.21.1: mismo contenido que la última beta, sin cambios de jugabilidad.

## 0.0.0-beta.2

- Pauta de 12 idiomas completa: nuevos `es_mx`, `fr_fr`, `it_it`, `pl_pl`, `ja_jp`, `ko_kr` y `zh_cn`; completados `de_de`, `pt_br`, `ru_ru` y `zh_tw` (los cuatro heredados del original).
- Correcciones de traducción: nombres de madera en ruso y alemán alineados con los términos vanilla, estandartes de flor de lis y helecho en `zh_tw` (venían en inglés).

## 0.0.0-beta.1

- Port de Terra Incognita 2.1-BETA (1.18.2) a Minecraft 1.21.1 (Forge 52.1.x), con lo usado de Cuneiform incorporado.
- Generación del mundo: 6 biomas propios con TerraBlender (llanura frondosa, bosque boreal y su claro, en versión nevada, arboleda de ginkgos), flores y vegetación también en biomas vanilla.
- Cuatro tipos de madera (manzano, avellano, alerce, ginkgo) con su juego completo de bloques, carteles, cofres, colmenas y barcas.
- Flores, guisantes de olor, lotos, nenúfares pequeños, juncos, musgo de caribú, turba, hierba florida, flores de cactus.
- Comida (avellanas, bayas ácidas, brotes de helecho y recetas derivadas), cesta, decoraciones de mimbre, abrojos, guirnalda.
- Mariposas que se pueden embotellar; patrones de estandarte (flor de lis, helecho, mariposa).
- Comercio del vendedor ambulante, dispensadores, compostables, colmenas para las abejas, esquilado de cactus, altura variable de cactus y caña.
- Idiomas: inglés, español (es_es), ruso, portugués (Brasil), alemán y chino tradicional.
- Integración opcional con JEI (receta de la guirnalda).
