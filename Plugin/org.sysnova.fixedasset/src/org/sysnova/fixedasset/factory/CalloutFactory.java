package org.sysnova.fixedasset.factory;

import java.util.ArrayList;
import java.util.List;

import org.adempiere.base.IColumnCallout;
import org.adempiere.base.IColumnCalloutFactory;
import org.compiere.model.MAssetTransfer;
import org.sysnova.fixedasset.model.CalloutA_Asset_TransferNew;

public class CalloutFactory implements IColumnCalloutFactory {

	@Override
	public IColumnCallout[] getColumnCallouts(String tableName, String columnName) {
		List<IColumnCallout> list = new ArrayList<IColumnCallout>();
		//Employee
		if (tableName.equalsIgnoreCase(MAssetTransfer.Table_Name)
				&& ((columnName.equalsIgnoreCase(MAssetTransfer.COLUMNNAME_AD_Org_ID)))) {
			//list.add((IColumnCallout) new CalloutA_Asset_TransferNew());
			list.add(new CalloutA_Asset_TransferNew());
		}

		return list != null ? list.toArray(new IColumnCallout[0]) : new IColumnCallout[0];
	}

}

