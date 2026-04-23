package org.sysnova.model;

import java.util.Vector;

import org.compiere.model.MUOM;
import org.compiere.util.Env;

/**
 * Data holder class for creating or updating Units of Measure (C_UOM).
 */
public class UOMDataHolder {

	private Vector<Object> uomVector;

	public UOMDataHolder(Vector<Object> uomVector) {
		this.uomVector = uomVector;
	}

	public String saveAndCompleteUOM(String trxName) {
		try {
			String name = (String) uomVector.get(0);
			String symbol = (String) uomVector.get(1);
			String code = (String) uomVector.get(2);

			int C_UOM_ID = org.compiere.util.DB.getSQLValue(trxName,
					"SELECT C_UOM_ID FROM C_UOM WHERE x12de355=? AND AD_Client_ID=?",
					code, Env.getAD_Client_ID(Env.getCtx()));

			MUOM uom = (C_UOM_ID > 0)
					? new MUOM(Env.getCtx(), C_UOM_ID, trxName)
					: new MUOM(Env.getCtx(), 0, trxName);

			uom.setName(name);
			uom.setUOMSymbol(symbol);
			uom.setX12DE355(code);
			uom.setDescription("Created via API");
			uom.saveEx();

			return "UOM " + uom.getX12DE355() + " saved successfully.";
		} catch (Exception e) {
			e.printStackTrace();
			return "error: " + e.getMessage();
		}
	}
}
