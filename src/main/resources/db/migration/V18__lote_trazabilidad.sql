-- V18: Trazabilidad de lote en picking
-- Agrega campo lote a detalle_picking para propagar el lote del inventario
-- al momento de liberar el pedido para picking (FEFO).

ALTER TABLE detalle_picking
    ADD COLUMN IF NOT EXISTS lote VARCHAR(50);

COMMENT ON COLUMN detalle_picking.lote IS
    'Número de lote del InventarioAlmacen desde donde se extrajo la unidad. Propagado en liberarParaPicking().';
