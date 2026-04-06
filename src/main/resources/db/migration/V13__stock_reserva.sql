-- ============================================================
-- V13: Reserva de stock al liberar pedido para picking (M2 LOGISTICS-AUDIT)
-- ============================================================
-- Agrega campo cantidad_reservada a inventario_almacen.
-- Stock total físico = cantidad_disponible + cantidad_reservada
--   cantidad_disponible → libre para asignar a nuevos pedidos
--   cantidad_reservada  → comprometida por DetallePicking pendientes
--
-- Flujo:
--   liberarParaPicking → disponible -= qty, reservada += qty  (+ crea DetallePicking)
--   confirmarPicking   → reservada  -= qty_pickeada
--   anularPedido       → reservada  -= qty_pendiente, disponible += qty_pendiente

ALTER TABLE inventario_almacen
    ADD COLUMN IF NOT EXISTS cantidad_reservada DECIMAL(12,3) NOT NULL DEFAULT 0;
