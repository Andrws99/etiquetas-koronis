# Diccionario de Datos del Sistema

| Nombre de la Tabla | Columna | Tipo | Nombre Real (Etiqueta) | 
| ----- | ----- | ----- | ----- | 
| **lalbprov** | numero_lap | Integer | Número Albarán | 
| **lalbprov** | linea_lap | Smallint | Linea | 
| **lalbprov** | articulo_lap | Char | Artículo | 
| **lalbprov** | descrip_lap | Char | Descripción | 
| **lalbprov** | cantidad_lap | Decimal | Cantidad | 
| **lalbprov** | precio_lap | Decimal | Precio | 
| **lalbprov** | dto_lap | Decimal | Descuento | 
| **lalbprov** | descuento_lap | Decimal | Importe Descuento | 
| **lalbprov** | total_lap | Money | Total Linea | 
| **lalbprov** | iva_lap | Smallint | Tipo IVA | 
| **lalbprov** | facuni_lap | Char | Unidades / Factor | 
| **lalbprov** | factor_lap | Decimal | Factor de Conversión | 
| **lalbprov** | ancho_lap | Decimal | Ancho | 
| **lalbprov** | largo_lap | Decimal | Largo | 
| **lalbprov** | grueso_lap | Decimal | Grueso | 
| **lalbprov** | volumen_lap | Decimal | Volumen | 
| **lalbprov** | linped_lap | Smallint | Linea Pedido | 
| **lalbprov** | cantidadfc_lap | Decimal | Cantidad con Factor | 
| **lalbprov** | color_lap | Char | Color | 
| **lalbprov** | preciomon_lap | Decimal | Precio Moneda | 
| **lalbprov** | totalmon_lap | Money | Total Moneda | 
| **lalbprov** | refer_lap | Char | Referencia | 
| **lalbprov** | pedprg_lap | Integer | Enlace Ped. Programado | 
| **lalbprov** | almacen_lap | Char | Almacén | 
| **lalbprov** | agente_lap | Char | Agente | 
| **lalbprov** | dto1_lap | Decimal | Descuento 1 | 
| **lalbprov** | dto2_lap | Decimal | Descuento 2 | 
| **lalbprov** | dto3_lap | Decimal | Descuento 3 | 
| **lalbprov** | dto4_lap | Decimal | Descuento 4 | 
| **lalbprov** | dto5_lap | Decimal | Descuento 5 | 
| **albprov** | numero_alp | Integer | Número Albarán | 
| **albprov** | albaran_alp | Char | N. Alb. Proveedor | 
| **albprov** | proveed_alp | Char | Proveedor | 
| **albprov** | fecha_alp | Date | Fecha Albarán | 
| **albprov** | observ_alp | Char | Observaciones | 
| **albprov** | almacen_alp | Char | Almacén | 
| **albprov** | total_alp | Money | Total Albarán | 
| **albprov** | factura_alp | Integer | N. Factura | 
| **albprov** | pedido_alp | Integer | Pedido | 
| **albprov** | moneda_alp | Char | Moneda | 
| **albprov** | cambio_alp | Decimal | Cambio Moneda | 
| **albprov** | recibpor_alp | Char | Recepcionado por | 
| **albprov** | fecrec_alp | Date | Fecha Recepción | 
| **albprov** | dto_alp | Decimal | Descuento | 
| **albprov** | tipo_alp | Char | Tipo Albarán | 
| **albprov** | dtopp_alp | Decimal | Dto. P. Pago | 
| **albprov** | formenv_alp | Char | Forma de Envío | 
| **albprov** | documento_alp | Char | N. Documento | 
| **albprov** | revisado_alp | Char | Revisado | 
| **albprov** | formpag_alp | Char | Forma de Pago | 
| **albprov** | agente_alp | Char | Agente | 
| **albprov** | centro_alp | Smallint | Centro | 
| **articulos** | codigo_art | Char | Código Artículo | 
| **articulos** | descrip_art | Char | Descripción | 
| **articulos** | familia_art | Char | Familia | 
| **articulos** | subfam_art | Char | SubFamilia | 
| **articulos** | bajomin_art | Decimal | Bajo Mínimo | 
| **articulos** | sobremax_art | Decimal | Sobre Máximo | 
| **articulos** | pvp_art | Decimal | Precio Venta | 
| **articulos** | emplaza_art | Char | Emplazamiento | 
| **articulos** | tipo_art | Char | Tipo | 
| **articulos** | grudto_art | Smallint | Grupo Descuento | 
| **articulos** | grucom_art | Smallint | Grupo Comisión | 
| **articulos** | gruiva_art | Smallint | Grupo I.V.A. | 
| **articulos** | cliente_art | Char | Cliente Habitual | 
| **articulos** | medida_art | Smallint | Tipo Medida | 
| **articulos** | ancho_art | Decimal | Ancho | 
| **articulos** | largo_art | Decimal | Largo | 
| **articulos** | grueso_art | Decimal | Grueso | 
| **articulos** | ctaven_art | Char | Cuenta Ventas | 
| **articulos** | ctacom_art | Char | Cuenta Compras | 
| **articulos** | actualiza_art | Char | Movimiento Almacén | 
| **articulos** | factor_art | Decimal | Factor Conversión | 
| **articulos** | desfac_art | Char | Descripción Factor | 
| **articulos** | unidad_art | Decimal | Unidad | 
| **articulos** | desuni_art | Char | Descripción Unidad | 
| **articulos** | etiqueta_art | Char | Etiqueta | 
| **articulos** | obtener_art | Char | Obtención | 
| **articulos** | lote_art | Decimal | Cantidad Lote | 
| **articulos** | enlace_art | Integer | Enlaces | 
| **articulos** | almacen_art | Char | Control de Almacén | 
| **articulos** | tipoenv_art | Char | Tipo Envase | 
| **articulos** | peso_art | Decimal | Peso | 
| **articulos** | envase_art | Char | Envase por Defecto | 
| **articulos** | capac_art | Decimal | Capacidad | 
| **articulos** | etialm_art | Char | Etiquetas Almacén | 
| **articulos** | tratam_art | Char | Tratamiento | 
| **articulos** | traza_art | Char | Trazabilidad | 
| **articulos** | activo_art | Char | Activo | 
| **articulos** | linprod_art | Char | Línea de Producto | 
| **articulos** | tipcom_art | Smallint | Tipo Componente | 
| **articulos** | fecalt_art | Date | Fecha de Alta | 
| **articulos** | fecbaj_art | Date | Fecha de Baja | 
| **articulos** | pverde_art | Char | Punto Verde | 
| **articulos** | fase_art | Char | Fase por Defecto | 
| **articulos** | bultos_art | Decimal | Bultos | 
| **articulos** | color_art | Char | Color | 
| **articulos** | merma_art | Decimal | % Merma | 
| **articulos** | tipopeso_art | Smallint | Tipo Peso | 
| **articulos** | acond_art | Char | Acondicionamiento | 
| **articulos** | colreq_art | Char | Color Obligatorio | 
| **articulos** | ajustefac_art | Char | Ajustar a Factor | 
| **articulos** | codcli_art | Char | Código Cliente | 
| **articulos** | lotemin_art | Decimal | Lote Minimo | 
| **articulos** | pesoneto_art | Decimal | Peso Neto | 
| **articulos** | pesoenv_art | Decimal | Peso Envase | 
| **articulos** | ventas_art | Char | Artículo para Ventas | 
| **articulos** | compras_art | Char | Artículo para Compras | 
| **articulos** | fabrica_art | Char | Artículo para Fabricación | 
| **articulos** | densidad_art | Decimal | Densidad | 
| **articulos** | facvta_art | Char | Factor por defecto en Ventas | 
| **articulos** | faccom_art | Char | Factor por defecto en Compras | 
| **articulos** | facreqvta_art | Char | Múltiplo Factor en Ventas | 
| **articulos** | facreqcom_art | Char | Múltiplo Factor en Compras | 
| **articulos** | canminvta_art | Decimal | Cantidad Mínima Venta | 
| **articulos** | canmincom_art | Decimal | Cantidad Mínima Compra | 
| **articulos** | comision_art | Decimal | Comisión | 
| **articulos** | addenv_art | Char | Añadir Envase en líneas | 
| **articulos** | ranking_art | Smallint | Ranking | 
| **articulos** | ccfam_art | Char | Familia Calidad Artículo | 
| **articulos** | pesoesc_art | Decimal | Peso Escurrido | 
| **articulos** | necprv_art | Char | Necesidades por Previsión | 
| **articulos** | web_art | Char | Web | 
| **articulos** | linfab_art | Char | Lin. Fabricacion | 
| **articulos** | pararan_art | Char | Partida Arancelaria | 
| **articulos** | lotefab_art | Decimal | Lote Fabricación | 
| **articulos** | clasif_art | Char | Clasificacion | 
| **articulos** | fecvta_art | Date | Fecha venta | 
| **articulos** | opclpe_art | Char | Opciones Pedido | 
| **articulos** | inflog_art | Char | Info. Log. | 
| **articulos** | prvlom_art | Char | Incluir Prev. Componentes Fab. | 
| **articulos** | canmaxvta_art | Decimal | Cant. Max. Vta. | 
| **articulos** | pesocaja_art | Decimal | Peso Caja | 
| **articulos** | nostock_art | Char | Fuera Stock | 
| **articulos** | invent_art | Char | Inventario | 
| **articulos** | impenvases_art | Char | Declaracion envases | 
| **articulos** | margenpvp_art | Decimal | % Margen | 
| **artcodbar** | codigo_acb | Serial | Código | 
| **artcodbar** | articulo_acb | Char | Artículo | 
| **artcodbar** | codbar_acb | Char | Código Barras | 
| **artcodbar** | cantidad_acb | Decimal | Cantidad | 
| **artcodbar** | edi_acb | Char | Codigo para EDI | 
| **artcodbar** | activo_acb | Char | Activo | 
| **artcodbar** | asin_acb | Char | Codigo ASIN | 