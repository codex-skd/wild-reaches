# Changelog

## 1.0.0 (Fabric 26.2)

- Primera versión estable para Fabric 26.2: mismo contenido que la última beta, sin cambios de jugabilidad.

## 0.0.0-beta.1 (Fabric 26.2)

- Primera versión para Fabric 26.2 (Loader 0.19.5, Fabric API 0.161.x), con el mismo contenido que la de NeoForge 26.2, incluidos los 12 idiomas.
- Eventos de NeoForge sustituidos por callbacks de Fabric API y seis mixins propios; modificadores de bioma con `BiomeModifications`, botín con `LootTableEvents.MODIFY` y comercios del vendedor como datos.
- Diferencias conocidas: otros mods no pueden vetar el crecimiento de cultivos en turba y el brote de helecho tira de forma independiente.
- Integración opcional con JEI (receta de la guirnalda), sin probar en ejecución.

## Línea NeoForge 26.2

## 0.0.0-beta.1 (NeoForge 26.2)

- Primera versión para NeoForge 26.2 (26.2.0.x), con el mismo contenido que la de Forge 26.2 y la integración opcional con JEI (receta de la guirnalda).
- Metadatos con `bannerFile`/`iconFile` en lugar de `logoFile`, obsoleto en NeoForge 26.2.

## Línea Forge 26.2

### 0.0.0-beta.1 (Forge 26.2)

- Primera versión para Minecraft 26.2 (Forge 65.1.x), con el mismo contenido que la 0.0.0-beta.2 de Forge 26.1.2.
- Adaptado a 26.2: nombres de la API renombrados, reglas de superficie de TerraBlender 26.2, copias de features vanilla regeneradas desde 26.2.
- Sin integración con JEI: no existe JEI para Forge 26.2.

## Línea Forge 26.1.2

### 0.0.0-beta.2 (Forge 26.1.2)

- Corregida la sincronización de las recetas especiales (guirnalda, estofados de brotes de helecho) con el cliente: el codec de red rechazaba la instancia cargada y podía desconectar a los jugadores.

## 0.0.0-beta.1 (Forge 26.1.2)

- Primera versión para Minecraft 26.1.2 (Forge 64.1.x), con el mismo contenido que la 0.0.0-beta.2 de Forge 1.21.1, incluidos los 12 idiomas.
- Adaptado a 26.1.2: barcas con entidad propia por madera, guirnalda como equipamiento teñible, comida con componentes de consumo, definiciones de items, recetas y worldgen en el formato nuevo, ofertas del vendedor ambulante como datos (siempre activas, sin opción de config).
- Sin integración con JEI: no existe JEI para Forge 26.1.2.

## Línea Forge 1.21.1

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
