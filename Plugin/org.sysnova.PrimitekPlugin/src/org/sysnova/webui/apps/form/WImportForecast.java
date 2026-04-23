/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/

/**
 * 	WImportFreezerInfo
 *   
 *
 * 
 * 
 * @author	shusmita @Sysnova.com
 * @date	July 01 , 2015
*/

package org.sysnova.webui.apps.form;

import java.io.BufferedReader;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.AdempiereWebUI;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.MForecast;
import org.compiere.model.MForecastLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;
import org.compiere.model.MWarehouse;
import org.compiere.model.MYear;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Fileupload;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.util.Callback;

import org.adempiere.webui.util.ReaderInputStream;
import org.adempiere.webui.util.ZKUpdateUtil;

import java.util.Date;
import java.text.DateFormat;
import java.text.SimpleDateFormat;

/*
 * Author: Ayesha
 */
public class WImportForecast extends CustomViewFormFactory implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	public ADForm getForm() {
		return form;
	}

	/**	Logger			*/
	
	private static CLogger log = CLogger.getCLogger(WImportForecast.class);


	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	ArrayList line_list=new ArrayList();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectionPanel1 = new Groupbox();
	private Groupbox grpSelectionPanel2 = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	Trx trx = null;
	private String			m_trxName = null;

	GridField m_gridField=null;

	private String info="";
	
	Panel parameterPanel = new Panel();
	Panel parameterPanel1 = new Panel();
	Panel parameterPanel2 = new Panel();
	
	
	int statusID=0; 
	boolean isSave=false;
	String versionNo="v 1.1 2011/06/26";
	int AD_Client_ID=0;
	int orgID=0; 
	int empID = 0;
	boolean isEntered=false; 

	Object orgFieldvalue = null;
	Button attachmentBtn=null;
	private InputStream m_file_istream;
	Label FileName=new Label("File Name");
	Label FileNameField=new Label("");
	
	Label orgLabel=new Label("Organization");
	private WTableDirEditor orgField;

	Label periodLabel=new Label("Period");
	private Listbox periodField = new Listbox();
	
	int C_Period_ID=0;
	int C_Year_ID=0;
	int AD_Org_ID=0;
	private Button bFile = new Button();
	
	/////////////////////////////////////
	private Label forecastTypeLabel = new Label("Forecast Type");
	private Listbox forecastTypeField = new Listbox();
	
	private Label yearLabel = new Label("Year"); 
	private Listbox yearField=new Listbox();

	private Label forecastLabel = new Label("Forecast"); 
	private Listbox forecastField=new Listbox();
	
	private Label wareHouseLabel = new Label("Warehouse");
	private Listbox wareHouseField = new Listbox();

	
	int forecast_type=0;
	int M_Forecast_ID=0;
	int AD_User_ID=0;
	int m_M_Warehouse_ID=0;	

	/////////////////////////////////////////////////////////
	
	public WImportForecast()
	{
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());
			 
			 if(AD_Org_ID <= 0){
				FDialog.error(m_WindowNo, form, "Error", " Don't Login with * Organization .");
				return;
			 }

			 m_M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
			 if(m_M_Warehouse_ID > 0){
				 MWarehouse wh=new MWarehouse(Env.getCtx(),m_M_Warehouse_ID,null);
				// if(!wh.getName().contains("WIP"))
					
				 if(!wh.get_ValueAsBoolean("isProductionWH"))
				{
					FDialog.error(m_WindowNo, form, "Error", " Please Login with Production Warehouse.");
					return;
				 }
			 }
			 else{
				FDialog.error(m_WindowNo, form, "Error", " Please Login with Production Warehouse.");
				return;
			 }
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
			 int StatusID =getStatusID();
			// if(StatusID==1)
			// {	 
				 createSelectionPanel();
			// }				
			 form.appendChild(grpSelectionPanel);

			 form.appendChild(confirmPanel);
			 form.setBorder("normal");
			 confirmPanel.setEnabled("Ok", true);
			 confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init

	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		//Org
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
 
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */
	private void createSelectionPanel ()
	{	
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		row1 = rows.newRow();
		AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());
		orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		
		orgField.setReadWrite(false);
		
		row1.appendCellChild(wareHouseLabel,1);
		wareHouseLabel.setStyle("font-weight: bold;");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		KeyNamePair[] wareHouseFieldKeyNamePair = getWareHouse();

		for (int i = 0; i < wareHouseFieldKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseFieldKeyNamePair[i].getName(), wareHouseFieldKeyNamePair[i]);
			if(wareHouseFieldKeyNamePair[i].getKey() == m_M_Warehouse_ID){
				wareHouseField.setSelectedIndex(i);
			}
		}
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addActionListener(this);
		wareHouseField.setStyle("width:250px;font-weight: bold;color:blue");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		wareHouseField.setEnabled(false);
		
		row1.appendCellChild(forecastTypeLabel,1);
		
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "Select"));
		list.add(new KeyNamePair(1, "Sales"));
		list.add(new KeyNamePair(2, "Purchase"));
		list.add(new KeyNamePair(3, "Manufacturing"));

        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        
		forecastTypeField.setRows(1);
		forecastTypeField.setMold("select");
		KeyNamePair[] forecastTypeFieldKeyNamePair = retValue;

		for (int i = 0; i < forecastTypeFieldKeyNamePair.length; i++)
		{
			forecastTypeField.appendItem(forecastTypeFieldKeyNamePair[i].getName(), forecastTypeFieldKeyNamePair[i]);	
			if(i==3){
				forecastTypeField.setSelectedIndex(i);
				forecast_type=3;
			}
			
		}
		forecastTypeField.setStyle("width:100%;font-weight: bold;color:blue");
		row1.appendCellChild(forecastTypeField,2);
		forecastTypeField.addActionListener(this);
		forecastTypeField.setEnabled(false);
		
		
		
		KeyNamePair[] forecastKeyNamePair = getforecast();
		forecastField.setRows(1);
		forecastField.setMold("select");
		forecastField.setWidth("100%");
		forecastField.removeAllItems();
		for (int i = 0; i < forecastKeyNamePair.length; i++)
		{
			forecastField.appendItem(forecastKeyNamePair[i].getName(), forecastKeyNamePair[i]);
		}
		
		forecastLabel.setStyle("font-weight: bold;color:#666699");	
		//row1.appendCellChild(forecastLabel.rightAlign(),1);
		//row1.appendCellChild(forecastField,4);
		forecastField.addEventListener(Events.ON_SELECT, this);

		row1.appendCellChild(yearLabel,1);
		yearField.setRows(1);
		yearField.setMold("select");
		KeyNamePair[] yearFieldKeyNamePair = getYear();

		for (int i = 0; i < yearFieldKeyNamePair.length; i++)
		{
			yearField.appendItem(yearFieldKeyNamePair[i].getName(), yearFieldKeyNamePair[i]);			
		}
		row1.appendCellChild(yearField,2);
		yearField.setStyle("width:100%;font-weight: bold;color:blue");
		yearField.addActionListener(this);
				
		KeyNamePair[] PeriodKeyNamePair = getPeriod();
		periodField.setRows(1);
		periodField.setMold("select");
		periodField.setWidth("100%");

		for (int i = 0; i < PeriodKeyNamePair.length; i++)
		{
			periodField.appendItem(PeriodKeyNamePair[i].getName(), PeriodKeyNamePair[i]);
		}
		
		periodLabel.setStyle("font-weight: bold;color:#666699");	
		row1.appendCellChild(periodLabel.rightAlign(),1);
		row1.appendCellChild(periodField,2);
		periodField.addEventListener(Events.ON_SELECT, this);
		
		/*attachmentBtn = new Button("Choose File");
		attachmentBtn.setTooltiptext("Press for uploading your desired File.");
		attachmentBtn.addEventListener(Events.ON_CLICK, this);
		attachmentBtn.setImage("/images/Attachment24.png");
		attachmentBtn.setStyle("height: 35px; width:150px;font-size:16px;font-weight:bold;color:#380000");
		row1.appendCellChild(attachmentBtn,1);
		*/
		
		row1 = rows.newRow();
		attachmentBtn = new Button("Choose File");
		attachmentBtn.setTooltiptext("Press for uploading your desired File.");
	//	attachmentBtn.addEventListener(Events.ON_CLICK, this);
		attachmentBtn.setImage("/images/Attachment24.png");
		attachmentBtn.setStyle("height: 35px; width:150px;font-size:16px;font-weight:bold;color:#380000");
		attachmentBtn.setUpload(AdempiereWebUI.getUploadSetting());
		attachmentBtn.addEventListener(Events.ON_UPLOAD, this);
	//	row1.appendCellChild(attachmentBtn,3);
		
		
		
		row1.appendCellChild(FileName,1);
		row1.appendCellChild(FileNameField,3);
		FileNameField.setStyle("font-weight:bold;font-size:16px");
		FileName.setStyle("font-weight:bold;font-size:16px;color:#380000");

		bFile.setLabel(Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.setUpload(AdempiereWebUI.getUploadSetting());
		bFile.addEventListener(Events.ON_UPLOAD, this);
		row1.appendCellChild(bFile,4);
		
		grpSelectionPanel.appendChild(parameterPanel);
		confirmPanel.setEnabled("Ok", false);
		
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel
	
	private KeyNamePair[] getPeriod()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = /*""
				+"SELECT C_Period_ID,name  FROM  C_Period  " 
				+" WHERE AD_Client_ID="+AD_Client_ID
				+" order by c_year_id asc";	*/
				" Select C_Period_ID,name,periodno from C_Period "
				+ " where ad_client_id="+AD_Client_ID
				+" and C_Year_ID = "+C_Year_ID
				+ " order by periodno ";
				
		
		
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getWareHouse()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select M_Warehouse_ID,name from M_Warehouse "
				+ " where ad_client_id="+AD_Client_ID
				+ " AND AD_Org_ID="+AD_Org_ID
				//+ " AND name like '%WIP%'"
				+" AND isProductionWH = 'Y'"
				+ " order by name ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	public void valueChange (ValueChangeEvent e)
	{
		String orderno="";
		Integer order =null;
		String name = e.getPropertyName();//"Date
		Object value = e.getNewValue();
	
	}	

	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();		
		
		if(source == periodField)
		{
			C_Period_ID=0;
			ListItem listPeriod = periodField.getSelectedItem();
			Object periodFieldValue =null;
			KeyNamePair periodFieldKeyNamePair = null;	

			if (listPeriod != null)
			{
				periodFieldKeyNamePair = (KeyNamePair)listPeriod.getValue();
				periodFieldValue= periodFieldKeyNamePair.getKey();
				C_Period_ID=Integer.valueOf( periodFieldValue+"").intValue();	
				
				MPeriod mpr=new MPeriod(Env.getCtx(),C_Period_ID,null);
				C_Year_ID=mpr.getC_Year_ID();
			}

		}
		else if (e instanceof UploadEvent) 
		{
			UploadEvent ue = (UploadEvent) e;
			processUploadMedia(ue.getMedia());
			enableOK();
			//invalidate();
		}
		else if (source == forecastTypeField){

			ListItem listItemwareHouse = forecastTypeField.getSelectedItem();
			Object wareHouseFieldvalue =null;
			KeyNamePair wareHouseFieldvalueKeyNamePair = null;
			forecast_type=0;

			if (listItemwareHouse != null)
			{
				wareHouseFieldvalueKeyNamePair = (KeyNamePair)listItemwareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldvalueKeyNamePair.getKey();
				forecast_type=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}	
			forecastField.removeAllItems();
			KeyNamePair[] forecastKeyNamePair = getforecast();
			forecastField.setRows(1);
			forecastField.setMold("select");
			forecastField.setWidth("200px");
			
			for (int i = 0; i < forecastKeyNamePair.length; i++)
			{
				forecastField.appendItem(forecastKeyNamePair[i].getName(), forecastKeyNamePair[i]);
			}
			
		}
		else if (source == yearField){

			ListItem listItemwareHouse = yearField.getSelectedItem();
			Object wareHouseFieldvalue =null;
			KeyNamePair wareHouseFieldvalueKeyNamePair = null;
			C_Year_ID=0;
			periodField.removeAllItems();

			if (listItemwareHouse != null)
			{
				wareHouseFieldvalueKeyNamePair = (KeyNamePair)listItemwareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldvalueKeyNamePair.getKey();
				C_Year_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
			
			KeyNamePair[] periodFieldKeyNamePair = getPeriod();

			for (int i = 0; i < periodFieldKeyNamePair.length; i++)
			{
				periodField.appendItem(periodFieldKeyNamePair[i].getName(), periodFieldKeyNamePair[i]);			
			}
		}
		
		else if (source == forecastField){

			ListItem listItemwareHouse = forecastField.getSelectedItem();
			Object wareHouseFieldvalue =null;
			KeyNamePair wareHouseFieldvalueKeyNamePair = null;
			M_Forecast_ID=0;
			if (listItemwareHouse != null)
			{
				wareHouseFieldvalueKeyNamePair = (KeyNamePair)listItemwareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldvalueKeyNamePair.getKey();
				M_Forecast_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}	
			
		}
/*
		if(source == attachmentBtn){
			line_list.clear();
			String csvFile = "";
			BufferedReader br = null;
			String line = "";
			String cvsSplitBy = ",";
			Media media = null;
			try 
			{
				media = Fileupload.get();
				if(media != null){
					csvFile=media.getName();
					FileNameField.setValue(csvFile);
				}
			} 
			//block
			catch (InterruptedException e1)
			{
				e1.printStackTrace();
			} //stop 18-11-2020
			//end block
			catch(Exception e1)
			{
				e1.printStackTrace();
			}
			
			if (media == null)
				return;
			
			if (media.isBinary())
				m_file_istream = media.getStreamData();
			else
				m_file_istream = new ReaderInputStream(media.getReaderData());
			
			log.config(media.getName());
			System.out.println(media.getName());
			
			if (m_file_istream == null)
				return;
			
			
			try
			{
				BufferedReader in = new BufferedReader(new InputStreamReader(m_file_istream));
							
				String s = null;
				String concat = "";
				
				while ((s = in.readLine()) != null)
				{
					line_list.add(s);
				}
				in.close();
			}
			catch (Exception e1)
			{
				log.log(Level.SEVERE, "", e);
			}
		 
		}
		*/
		if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	
	
			isCheck();

		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
	
		else
		{			
			enableOK();
		}
	}	//	actionPerformed
	
	
	private void isCheck()
	{
		String fileName=FileNameField.getValue();
		if(!fileName.endsWith(".csv")){
			FDialog.error(m_WindowNo, form, "Error","File Should be in CSV Format.Please try to import a csv file with separator coma (,) separator.");
			return;
		}
		M_Forecast_ID=getForecast();;
		String msg="";
		if(M_Forecast_ID>0) {
			msg= "Forecast already exist with this selection. So data will be updated within this forecast.";			
		}
		
		AD_User_ID= Env.getAD_User_ID(Env.getCtx());
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		for (int i=0;i<line_list.size();i++) {
			
			String line=(String)line_list.get(i);
			String[] linesplit=line.split(",");
			
			//String terrCode="";
			//String prodCode="";
			//String target="";
			
			String warehouse="";
			String prodCode="";
			String period="";
			String date="";
			String prd_date="";

			String qty="";
			
			
			int maxlength=linesplit.length;
			
			if (maxlength > 0){
				if(maxlength >= 1)
					prodCode=linesplit[0];					
				if(maxlength >= 2)
					qty=linesplit[1];
				if(maxlength >= 3)
					date=linesplit[2];
				//check maxlength as previous line
				if(maxlength >= 4)	
					prd_date=linesplit[3];
				
				/*if(maxlength >= 4)
					period=linesplit[3];
				if(maxlength >= 5)
					date=linesplit[4];				
				if(maxlength >= 4)
					date=linesplit[3];*/
				
				/*int warehouse_ID=get_warID(warehouse);
				if(warehouse_ID == 0){
					FDialog.error(m_WindowNo, form, "Warehouse  not found with name : "+warehouse);
					return;
				}*/
				
				int prod_id=get_prodID(prodCode);

				if(prod_id == 0){
					FDialog.error(m_WindowNo, form, "Product not found for product code : "+prodCode);
					return;
				}
				/*int c_period_ID=get_periodID(period);

				if(c_period_ID == 0){
					FDialog.error(m_WindowNo, form, "Period not found for  : "+period);
					return;
				}
				*/
				
				
				Timestamp promisedate = null ;
				try {
					DateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");
				    Date parsedDate = dateFormat.parse(date);
				    promisedate = new java.sql.Timestamp(parsedDate.getTime());
				    System.out.println(promisedate);
				} catch(Exception e) { //this generic but you can control another types of exception
					FDialog.error(m_WindowNo, form, "date(\"MM/DD/YYYY\") not correct : "+date);
					return;
				}
				
				Timestamp prod_date ;
					
				try {
					DateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");
				    Date parsedDate = dateFormat.parse(prd_date);
				    prod_date = new java.sql.Timestamp(parsedDate.getTime());
				    System.out.println(prod_date);
				} catch(Exception e) { //this generic but you can control another types of exception
					FDialog.error(m_WindowNo, form, "date(\"MM/DD/YYYY\") not correct : "+date);
					return;
				}
				
				/*C_Period_ID=0;
				
				String sql = 	" select c_period_id, name from c_period where" +
						" '" +promisedate+
						"'::date between startdate and enddate" +
						" and ad_client_id = "+AD_Client_ID;
					try
					{
						PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
						ResultSet rs = pstmt.executeQuery();
						if (rs.next())
						{
							C_Period_ID=rs.getInt(1);
						}
					rs.close();
					pstmt.close();
					pstmt = null;
				}
				catch (SQLException e)
				{
					FDialog.error(m_WindowNo, "C_Period_ID Not Found For Date: "+promisedate);
					return;
				}
				if(C_Period_ID<1){
					FDialog.error(m_WindowNo, "C_Period_ID Not Found For Date: "+promisedate);
					return;
				}
				line=line+","+C_Period_ID;
				line_list.set(i, line);*/
				
				BigDecimal Quantity = new BigDecimal(qty);
				
				if(Quantity.compareTo(Env.ZERO)<=0) {
					FDialog.error(m_WindowNo, form, "Quantity not found for Product : "+prodCode);
					return;
				}
				
				
			}
		}
		/*boolean ask=FDialog.ask(m_WindowNo, form," Do you want to save ?");
		if(ask)
		{	
			save_record();
		}*/
		try {
			
			FDialog.ask(m_WindowNo,form,"", " Do you want to save ? "+msg, new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							save_record();
							
						}
						else {
							return;
						}
						
				}
			});
		} 
		catch (Exception e) {
			
		}
	}
	

	private boolean isSelectionSelected (Object source)
	{
		boolean retValue = false;
		
		if (source instanceof Checkbox)
			retValue = ((Checkbox)source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio)source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);
		
		return retValue;
	}	//	isSelected
	
	
	private void save_record() 
	{

		
		String info="";
		String line = "";
		Boolean isCommit=true;
		String errorInfo="";
		
		
		try
		{
			trx = Trx.get(Trx.createTrxName("ImportTerrTarget"), true);
			System.out.println("WImportTerrTarget.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	
	      	if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
	      	}
	      	else { // Transaction is not active
	      		info=info+ "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info+"<br>"+"Order Not Save");
				return;
			}
			
			if(trx.isActive()){	
				Boolean isForecastCreated=false;
				
				for (int i=0;i<line_list.size();i++) {
					
					line=(String)line_list.get(i);
					String[] linesplit=line.split(",");

					String warehouse="";
					String prodCode="";
					String promise_date="";
					String qty="";
					String production_date="";

					
					int maxlength=linesplit.length;
					
					if (maxlength > 0){
						if(maxlength >= 1)
							prodCode=linesplit[0];					
						if(maxlength >= 2)
							qty=linesplit[1];
						if(maxlength >= 3)
							promise_date=linesplit[2];
						if(maxlength >= 4)
							production_date=linesplit[3];
								
					}
					
					/*int warehouse_ID=get_warID(warehouse);
					if(warehouse_ID == 0){
						FDialog.error(m_WindowNo, form, "Warehouse  not found with name : "+warehouse);
						return;
					}*/
					
					int prod_id=get_prodID(prodCode);

					if(prod_id == 0){
						FDialog.error(m_WindowNo, form, "Product not found for product code : "+prodCode);
						return;
					}
					
					/*int c_period_ID=Integer.valueOf(linesplit[4]+"").intValue();    //get_periodID(period);

					if(c_period_ID == 0){
						FDialog.error(m_WindowNo, form, "Period not found for  : "+period);
						return;
					}*/
					
					Timestamp promisedate =null;
					
					try {
						DateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");
					    Date parsedDate = dateFormat.parse(promise_date);
					    promisedate = new java.sql.Timestamp(parsedDate.getTime());
					    System.out.println(promisedate);
					} catch(Exception e) { 
					    e.printStackTrace();
					}
					
					Timestamp productiondate =null;
					
					try {
						DateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");
					    Date parsedDate = dateFormat.parse(production_date);
					    productiondate = new java.sql.Timestamp(parsedDate.getTime());
					    System.out.println(productiondate);
					} catch(Exception e) { 
					    e.printStackTrace();
					}
					
					BigDecimal Quantity = new BigDecimal(qty);
					
					//please suggest if already forecast exist the update
					
					
					if(!isForecastCreated && Quantity.compareTo(Env.ZERO) > 0 && M_Forecast_ID<=0 ){
						MForecast fs=new MForecast(Env.getCtx(),M_Forecast_ID,get_TrxName());
						MYear year=new MYear(Env.getCtx(),C_Year_ID,null);
						MPeriod period=new MPeriod(Env.getCtx(),C_Period_ID,get_TrxName());

						String forecastType="";
						
						if(forecast_type == 1) forecastType="S";
						if(forecast_type == 2) forecastType="P";
						if(forecast_type == 3) forecastType="M";
						
						fs.setAD_Org_ID(AD_Org_ID);
						fs.setC_Year_ID(C_Year_ID);
						fs.setC_Calendar_ID(year.getC_Calendar_ID());
						fs.setName(forecastType+" Forecast of "+period.getName());
						fs.setDescription("Saved From Import Forcast Form.");
						//fs.setM_PriceList_ID(1000001);
						///fs.setforecast_type("M");
						//fs.setType(forecastType);
						fs.set_ValueOfColumn("Type", forecastType);
						
						if(fs.save()){
							isForecastCreated=true;
							M_Forecast_ID=fs.getM_Forecast_ID();
							info=info+" Saved Successfully. Forecast : "+fs.getName()+" . ID : "+M_Forecast_ID;

						}
						else{
							info=info+" Forecast not saved.";
							isCommit=false;
						}
					}
					
					if(M_Forecast_ID > 0 && isCommit==true && Quantity.compareTo(Env.ZERO) > 0) {
						int forecastLine_ID=getForecastLine(prod_id);

						MForecastLine fln = new MForecastLine(Env.getCtx(), forecastLine_ID, trx.getTrxName());
						fln.setM_Forecast_ID(M_Forecast_ID);
						fln.setM_Warehouse_ID(m_M_Warehouse_ID);
						fln.setQty(Quantity);
						fln.setM_Product_ID(prod_id);
						fln.setC_Period_ID(C_Period_ID);
						fln.setSalesRep_ID(AD_User_ID);
						
						if(promisedate != null)
							fln.setDatePromised( promisedate);
						if(productiondate != null)
							fln.set_ValueOfColumn("DateReceived",productiondate) ;
											
						boolean IsSave = fln.save();
						if (IsSave == false)
	    				{
							isCommit=false;
	    				}
					}
					
				}
		 
			
			if (isCommit==true) {
				trx.getConnection().commit();
				try {
					SessionManager.getAppDesktop().closeActiveWindow();
				} catch (Exception e3) {
					System.out.println("Active Desktop closing exception e3:::"+ e3.getMessage());
				}
				isSave = true;
				String in="<font color=blue face=verdana>Imported Successfully</font><br><font size=2 face=verdana>"+info+"</n>"+errorInfo;				
				FDialog.info(m_WindowNo, form, in);
			}
			else{
				System.out.println("Roll backing ");
				try {
					trx.getConnection().rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				String in="<font color=red face=verdana>Transaction has been rollbacked</font><br><font size=2 face=verdana>"+info;
				isSave = true;
				FDialog.info(m_WindowNo, form, in);
			}
			}
	      }
		
		catch(Exception e)
		{
			info = "Failure  ::: "+e;
			FDialog.info(m_WindowNo, form, e.getMessage());
			trx.rollback();
			isSave  = false;
			
		}
		finally
		{
			if(trx !=null)
			{
				trx.close();
			}
			trx = null; 
		}
		
	}
	
	private int getForecast()
	{
		int forecast_id=0;
		String type="";
		
		if(forecast_type == 1) type="S";
		if(forecast_type == 2) type="P";
		if(forecast_type == 3) type="M";

        StringBuffer sql = new StringBuffer(
              " Select fc.M_Forecast_ID from M_Forecast fc"
              + " Join M_ForecastLine fcl on (fc.M_Forecast_ID=fcl.M_Forecast_ID) "
            + " where fcl.C_Period_ID="+C_Period_ID+""
            + " and fc.ad_org_id="+AD_Org_ID+""
            + " and fc.type='"+type+"'"
            + " and fc.C_Year_ID="+C_Year_ID
           );
        
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			if(rs.next()){
				forecast_id=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return forecast_id;
	}
	private int getForecastLine(int prod_id)
	{
		int forecastLine_id=0;

        StringBuffer sql = new StringBuffer(
              " Select fcl.M_ForecastLine_ID from M_ForecastLine fcl "
            + " where fcl.M_Forecast_ID="+M_Forecast_ID+""
            + " and fcl.m_warehouse_id="+m_M_Warehouse_ID+""
            + " and fcl.M_Product_ID="+prod_id+""

           );
        
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			if(rs.next()){
				forecastLine_id=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return forecastLine_id;
	}
	/**
	 * 	Set Trx
	 *	@param trxName transaction
	 */
	
	public void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx

	/**
	 * 	Get Trx
	 *	@return transaction
	 */
	public String get_TrxName()
	{
		return m_trxName;
	}	//	getTrx
	private int getTerrSalesTarget_ID(int terr_id,String trxName){
		
		int salesTarget_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		ResultSet rs=null;
		PreparedStatement pstmt=null;		
		
		String sql = " Select T_SalesTarget_ID from T_SalesTarget sp "+
					 " where sp.ad_client_id = "+AD_Client_ID+ " and sp.c_year_id="+C_Year_ID+
					 " and sp.AD_Org_ID = "+AD_Org_ID +
					 " and sp.C_SalesRegion_ID="+terr_id
					 ;
				
		pstmt = DB.prepareStatement(sql.toString(), trxName);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){				
				salesTarget_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return salesTarget_ID;
	}
	
	private int getTerrSalesTargetLine_ID(int terrTarget_id,int prod_ID,String trxName){
		
		int salesTarget_ID=0;

		ResultSet rs=null;
		PreparedStatement pstmt=null;		
		
		String sql = " Select sl.T_SalesTargetLine_ID from T_SalesTargetLine sl " +			 
			 	 " where T_SalesTarget_ID="+terrTarget_id+" and M_Product_ID="+ prod_ID+
			 	 " and sl.AD_Org_ID ="+AD_Org_ID
					 ;
				
		pstmt = DB.prepareStatement(sql.toString(), trxName);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){				
				salesTarget_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return salesTarget_ID;
	
	}

	private int get_prodID(String prodCode){
		int M_Product_ID=0;		 
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		
	    String sql = " SELECT M_Product_ID FROM M_Product "
	    			+" WHERE value = '"+prodCode+"' and AD_Client_ID="+AD_Client_ID;
	
	    try
	    {
	        PreparedStatement pstmt = DB.prepareStatement(sql, null);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next())
	        {
	        	M_Product_ID = rs.getInt(1);
	        }
	        rs.close();
	        pstmt.close();
	    }
	    catch (SQLException exception)
	    {
	        log.log(Level.SEVERE, sql, exception);
	    }
	    return M_Product_ID;
	}	

	private int get_terrID(String value){
		int C_SalesRegion_ID=0;	
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		
	    String sql = " SELECT C_SalesRegion_ID FROM C_SalesRegion "
	        		+" WHERE value = '"+value+"'"
	        		+" and levelno=(select max(levelno) from C_SalesRegion where ad_org_id="+AD_Org_ID+")"
	    			+" and AD_Org_ID = "+AD_Org_ID;
	
	    try
	    {
	        PreparedStatement pstmt = DB.prepareStatement(sql, null);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next())
	        {
	        	C_SalesRegion_ID = rs.getInt(1);
	        }
	        rs.close();
	        pstmt.close();
	    }
	    catch (SQLException exception)
	    {
	        log.log(Level.SEVERE, sql, exception);
	    }
	    return C_SalesRegion_ID;
	}
	
	private int get_warID(String value){
		int C_SalesRegion_ID=0;	
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		
	    String sql = " SELECT M_Warehouse_ID FROM M_Warehouse "
	        		+" WHERE name = '"+value+"'"
	        		;
	
	    try
	    {
	        PreparedStatement pstmt = DB.prepareStatement(sql, null);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next())
	        {
	        	C_SalesRegion_ID = rs.getInt(1);
	        }
	        rs.close();
	        pstmt.close();
	    }
	    catch (SQLException exception)
	    {
	        log.log(Level.SEVERE, sql, exception);
	    }
	    return C_SalesRegion_ID;
	}
	
	
	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = true;
	/*	Object orgFieldValue = orgField.getValue();

		   if ((orgFieldValue != null && orgFieldValue.toString().length() > 0))
		   {
			   OK=true;
		   }
		   else
		   {
			   OK=false;
		   } */
		confirmPanel.setEnabled("Ok", OK);
	}

	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */

	public void lockUI ()
	{
		Clients.showBusy("Processing..."); //, true); //18-11-2020
	}   //  lockUI

	/**
	 *  Unlock User Interface.
	 *  Called from the Worker when processing is done
	 *  @param pi result of execute ASync call
	 */
	public void unlockUI ()
	{		
		Clients.showBusy(null); //, false); //18-11-2020
	}   //  unlockUI
	

	
	/*
	 * @date 
	 */
	public int getStatusID()
	{
		return statusID;
	}
	
	/*
	 * @date
	 */
	public void setStatusID(int status_id)
	{
		statusID=status_id;
	}
	

	/*
	 * @date
	 */
	public int getOrgID()
	{
		return orgID;
	}
	
	/*
	 * @date
	 */
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}

	/**
	 * 
	 * Session Close Function
	 * 
	 */
	public void sessionClose()
	{
		try
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		catch (Exception e3) 
		{
			System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
		}
		
		if(isSave) // CO
		{	
			if(info !=null && !info.equals(""))
			{
				info="<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
				/*boolean ask1=FDialog.ask(m_WindowNo, form,"" ,info);
				if(ask1)
				{	
	
				}*/	
				try {
					
					FDialog.ask(m_WindowNo,form,"", info, new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{

									
								}
								else {
									return;
								}
								
						}
					});
				} 
				catch (Exception e) {
					
				}
				
			}
		}
		else 
		{
			FDialog.info(m_WindowNo, form, info);
		}
	}
	
	private void processUploadMedia(Media media) {
		if (media == null)
			return;
		
		if (media.isBinary()) {
			m_file_istream = media.getStreamData();
		}
		else {
			
				m_file_istream = new ReaderInputStream(media.getReaderData());			
		}
		
		if (log.isLoggable(Level.CONFIG)) log.config(media.getName());
		bFile.setLabel(media.getName());
		FileNameField.setValue(media.getName());
		cmd_reloadFile();
	}
	


	private void cmd_reloadFile() {
		
		if (m_file_istream == null)
			return;
		
		line_list.clear();
		try
		{
			BufferedReader in = new BufferedReader(new InputStreamReader(m_file_istream));
						
			String s = null;
			String concat = "";
			
			while ((s = in.readLine()) != null)
			{
				line_list.add(s);
			}
			in.close();
		}
		catch (Exception e1)
		{
			log.log(Level.SEVERE, "", e1);
		}
		
	}
	
	private KeyNamePair[] getYear()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_Year_ID,fiscalyear from C_Year "
				+ " where ad_client_id="+AD_Client_ID
				+ " order by fiscalyear ";

		return DB.getKeyNamePairs(sql,true);
	}

	private KeyNamePair[] getforecast()
	{
		
		String type="";
		
		if(forecast_type == 1) type="S";
		if(forecast_type == 2) type="P";
		if(forecast_type == 3) type="M";

		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select fc.M_Forecast_ID, fc.name from M_Forecast fc "
	            + " where fc.ad_org_id="+AD_Org_ID
	            + " and fc.type='"+type+"'"
	            + " and fc.C_Year_ID="+C_Year_ID;

		return DB.getKeyNamePairs(sql, true);
	}
	
	private int get_periodID(String name){
		int C_Period_ID=0;		 
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		
	    String sql = " SELECT C_Period_ID FROM C_Period "
	    			+" WHERE name = '"+name+"' and AD_Client_ID="+AD_Client_ID;
	
	    try
	    {
	        PreparedStatement pstmt = DB.prepareStatement(sql, null);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next())
	        {
	        	C_Period_ID = rs.getInt(1);
	        }
	        rs.close();
	        pstmt.close();
	    }
	    catch (SQLException exception)
	    {
	        log.log(Level.SEVERE, sql, exception);
	    }
	    return C_Period_ID;
	}	
	
	/*
	 * 
	 * Print the shipments
	 */

}