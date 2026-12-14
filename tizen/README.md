# La Grada para Samsung TV (Tizen)

App envoltorio: abre la web a pantalla completa y traduce la tecla RETURN al botón atrás de la web.

## Requisitos
- Tizen Studio con el paquete "TV" y el "Certificate Manager" (Samsung).
- Cuenta Samsung (gratis) para generar los certificados.
- La TV en **modo desarrollador** y en la misma red que el ordenador.

## Activar modo desarrollador en la TV
1. Menú > Aplicaciones > busca "12345" en el cuadro de búsqueda y pulsa OK.
2. Aparece el diálogo de desarrollador: activa y escribe la IP del ordenador.
3. Reinicia la TV.

## Certificados
En Certificate Manager: crea un perfil, autor, y un certificado de **distribuidor**.
El distribuidor se firma con el **DUID** de la TV (`sdb shell 0 getduid`), así que
el `.wgt` solo valida en ese televisor.

## Compilar e instalar
sdb connect <IP_DE_LA_TV>:26101
tizen build-web -e . # genera .buildResult
tizen package -t wgt -s <perfil> -- .buildResult
sdb install <perfil>/LaGrada.wgt

## Notas
- Cambiar la TV o el DUID obliga a regenerar el certificado de distribuidor.
- El vídeo propio (hls.js) puede no arrancar en el navegador de Tizen; si pasa,
  los títulos que usan iframe sí deberían ir.
