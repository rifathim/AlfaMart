package org.sysnova.fixedasset.factory;

import org.adempiere.base.IProcessFactory;
import org.compiere.process.ProcessCall;
import org.sysnova.fixedasset.process.CreateFADepForecast;
import org.sysnova.fixedasset.process.FAForecastProcessed;

public class ProcessFactory implements IProcessFactory{

	@Override
	public ProcessCall newProcessInstance(String className) {
		
		if(className.equals("org.sysnova.fixedasset.process.CreateFADepForecast"))
		{
			return new CreateFADepForecast();
		}
		else if(className.equals("org.sysnova.fixedasset.process.FAForecastProcessed"))
		{
			return new FAForecastProcessed();
		}
		return null;
	}
}
