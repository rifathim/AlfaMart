package org.sysnova.model;

import java.math.BigDecimal;
import java.util.Vector;

import org.compiere.model.MProduct;
import org.compiere.util.Env;

/**
 * Data holder for Product creation and updates.
 */
public class ProductDataHolder {

	private Vector<Object> productVector;

	public ProductDataHolder(Vector<Object> productVector) {
		this.productVector = productVector;
	}

	public String saveAndCompleteProduct(String trxName) {
		try {
			String name = (String) productVector.get(0);
			String value = (String) productVector.get(1);
			int C_UOM_ID = (int) productVector.get(2);
			BigDecimal price = (BigDecimal) productVector.get(3);

			int M_Product_ID = org.compiere.util.DB.getSQLValue(trxName,
					"SELECT M_Product_ID FROM M_Product WHERE Value=? AND AD_Client_ID=?",
					value, Env.getAD_Client_ID(Env.getCtx()));

			MProduct product = (M_Product_ID > 0)
					? new MProduct(Env.getCtx(), M_Product_ID, trxName)
					: new MProduct(Env.getCtx(), 0, trxName);

			product.setValue(value);
			product.setName(name);
			product.setC_UOM_ID(C_UOM_ID);
			product.setIsStocked(true);
			product.setIsSold(true);
			product.setIsPurchased(true);
			product.setDescription("Created via API");
			product.setC_TaxCategory_ID(1000000); // optional default
			product.saveEx();

			if (price != null && price.compareTo(BigDecimal.ZERO) > 0) {
				product.set_ValueOfColumn("PriceStd", price);
			}

			return "Product " + product.getValue() + " saved successfully.";
		} catch (Exception e) {
			e.printStackTrace();
			return "error: " + e.getMessage();
		}
	}
}
