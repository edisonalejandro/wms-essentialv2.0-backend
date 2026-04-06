-- ============================================================
-- V12: Corrección código de movimiento Traspaso RF (M1 LOGISTICS-AUDIT)
-- ============================================================
-- El TraspasoRfService usaba sis_transaccion=200 (Carga Máquina) de forma
-- incorrecta para el traspaso intra-almacén (consolidación de LPN).
-- Se asigna el código 303 = Consolidación LPN / Traspaso Intra-Almacén.
--
-- Tabla de códigos de transacción actualizada:
--   100 = Ingreso Compra
--   110 = Ingreso Traspaso (inter-almacén)
--   120 = Ingreso Devolución
--   200 = Carga Máquina
--   301 = Almacenamiento LPN
--   302 = Reubicación Producto
--   303 = Consolidación LPN (Traspaso Intra-Almacén) ← NUEVO
--   400 = Ajuste Inventario
--   500 = Reposición
--   600 = Picking Pedido
--   610 = Picking Ola
--   620 = Despacho Traspaso
--   650 = Packing
--   660 = Despacho
--   700 = Ret.LPN   710 = Lib.LPN   720 = Ret.Ubic
--   730 = Lib.Ubic  740 = Ret.Prod  750 = Lib.Prod
--   800 = Conteo Cíclico

-- Corregir registros históricos que usaron 200 por error desde TraspasoRf.
-- Solo se corrigen los que tienen cod_ubicacion2 poblado (patrón exclusivo del traspaso RF).
UPDATE movimiento_transaccional
SET    sis_transaccion = 303
WHERE  sis_transaccion = 200
  AND  cod_ubicacion2 IS NOT NULL;
