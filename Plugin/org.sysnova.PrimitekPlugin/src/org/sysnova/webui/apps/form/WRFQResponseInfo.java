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

/***********************************************************************
 * 																		*
 * @work- This form to create payment for one or more than one invoice  *
 * 																		*
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       May 10 , 2017 									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRefList;
import org.compiere.model.MRfQ;
import org.compiere.model.MRfQLine;
import org.compiere.model.MRfQLineQty;
import org.compiere.model.MRfQResponse;
import org.compiere.model.MRfQResponseLine;
import org.compiere.model.MRfQResponseLineQty;
import org.compiere.model.MUOM;
import org.sysnova.model.MRfQResponseExt;
import org.sysnova.model.MRfQResponseLineQtyExt;
import org.sysnova.model.X_T_WinnerHistory;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.adempiere.exceptions.DBException;
import org.adempiere.webui.apps.AEnv;

public class WRFQResponseInfo extends Window implements EventListener , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WRFQResponseInfo.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList RFQResponseLQ_List = new ArrayList();
	
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName="WResponseLinePrice";
		
	int orgID=0; 
	int m_C_BPartner_ID=0;
	
	private String info="";
	    
	Grid productLayout = new Grid();
	
	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	
	private Groupbox grptotalPanel = new Groupbox();		
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	///Panel totalPanel = new Panel();

	int statusID=0; 
	boolean isSave=false; 
	String versionNo="";

	Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat("#,###.##");
	
	private int	m_WindowNo;
	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1=null;
	private boolean isupdated = false;
	//Grid TotalLayout = new Grid();
	//Rows TotalRows = TotalLayout.newRows();
//	Row TotalRow = null;
	//BigDecimal totalAmt = Env.ZERO;
	//BigDecimal totalCrAmt = Env.ZERO;
	//BigDecimal totalDrAmt = Env.ZERO;
	
	private ArrayList m_changeList = new ArrayList();
	
	public WRFQResponseInfo()
	{
	}

	public WRFQResponseInfo(int window_no,int rfqresponse_ID)
	{
		m_WindowNo=window_no;
		C_rfqresponse_ID=rfqresponse_ID;
		initForm();
		this.setHeight("90%");
		this.setWidth("99%");
		AEnv.showWindow(this);
	}
		
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	int GrossM_rmatype_id=0;
	int invM_rmatype_id=0;
	
	protected void initForm()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			 confirmPanel.addActionListener(Events.ON_CLICK, this);

			 int StatusID =getStatusID();
			 
			 createMainPanel();
			 createSelectionPanel();
			 addtotalPanel();
			 addColumnsLine();
			 ArrayList rfqResponse_List=getResponseLine();
			 for(int i=0;i<rfqResponse_List.size();i++){
				 int responseline_ID=(Integer)rfqResponse_List.get(i);
				 addResponseLineDetail(i+1,responseline_ID);
			 }
			 updateTotalPrice();
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	private ArrayList getResponseLine(){
		ArrayList data1=new ArrayList();

		String sql = "Select c_rfqresponseline_id from c_rfqresponseline where c_rfqresponse_id= "+C_rfqresponse_ID
				+" and isActive='Y' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				data1.add(rs.getInt(1));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return data1;
	}
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		df.setMinimumFractionDigits(2);	
		
		MLookup partnerL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 2893 /* C_bpartner.C_bpartner_ID*/,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 192 /* C_BPartner Customers */,
				false, "");
		bpartnerSearch= new WTableDirEditor("C_BPartner_ID", true, false, true,partnerL);
		bpartnerSearch.addValueChangeListener(this);
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */

	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		this.getChildren().clear();

		m_selectionList.clear();
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");
		
		Caption c1=new Caption("Response");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("Response Line Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.setStyle("height:65%; width:98%;left:1%;right:1%;position:absolute; overflow:auto;background-color:#F5FFFA");
		this.appendChild(grptotalPanel);
				
		grpTotal.setStyle("height:6%;overflow:auto;position:absolute;width:99%;top:87%;");
		this.appendChild(grpTotal);
					
		confirmPanel.setStyle("height:30px; width:12.5%;top:94%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
	}	//	createMainPanel
	
	public void addColumnsLine(){
		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}

		if(productRow !=null)
		{
			productRow.getChildren().clear();
		}
		if(productColRow1 !=null)
		{
			productColRow1.getChildren().clear();
		}
		if(productRows1 !=null)
		{
			productRows1.getChildren().clear();
		}
		
		m_selectionList.clear();
		m_changeList.clear();
		
		Caption title2 = new Caption("Response Line Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		
		HeaderPanel.appendChild(entryPanelLayout);
		HeaderPanel.setStyle("height:50px; width:100%;");		
		grptotalPanel.appendChild(HeaderPanel);
		
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:80%; width:99%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);
		
		productColRow =productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
		
		productColRow1 =productRows1.newRow();
		productColRow1.setStyle("border-width:0.1px;background-color :#ADD8E6");
		
		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);

		t=new Label("Line No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("Product Code");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,2);
		
		t=new Label("Product Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,3);
				
		t=new Label("UOM");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("Specification");
		t.setStyle("font-weight:bold;color:blue");
		t.setTooltiptext("Specification");
		productColRow1.appendCellChild(t,2);
				
		t=new Label("Manufacturer");
		t.setStyle("font-weight:bold;color:blue");
		t.setTooltiptext("Manufacturer");
		//productColRow1.appendCellChild(t,2);
		
		t=new Label("Brand");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,2);
		
		t=new Label("Origin");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow1.appendCellChild(t,2);
		
		t=new Label("RFQ Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,2);		
		
		t=new Label("Available Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,2);
		
		t=new Label("Quotation Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,2);
				
		t=new Label("Quoted Price");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,2);
		
		t=new Label("Negotiate Price");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,2);
				
		t=new Label("VDS Type");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("Is Tariff Rate");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("VAT Rate");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("SD Rate");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("TDS Type");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("Tax Amount");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow1.appendCellChild(t,2);
		
		t=new Label("Total");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,2);
		
		t=new Label("Winner");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow1.appendCellChild(t,2);
						
	}
	
	private void addResponseLineDetail (int sl,int responseline_ID)
	{
		productColRow =productRows.newRow();
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F5F5FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #FFF5FF");
		cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(false);
		cb.addActionListener(this);		
		
		Checkbox db = new Checkbox();
		db.setSelected(false);
		db.setEnabled(true);
		db.addActionListener(this);
		productColRow.appendCellChild(cb,1);
		Vector line=new Vector();
		
		MRfQResponseLine rfqResL=new MRfQResponseLine(Env.getCtx(),responseline_ID,null);
		MRfQResponse rfqRes=new MRfQResponse(Env.getCtx(),rfqResL.getC_RfQResponse_ID(),null);
		MRfQ rfq=new MRfQ(Env.getCtx(),rfqRes.getC_RfQ_ID(),null);
		MRfQLine rfqL=new MRfQLine(Env.getCtx(),rfqResL.getC_RfQLine_ID(),null);
		String sql ="select c_rfqResponselineqty_ID from c_RfQResponseLineQty where c_RfQResponseLine_id="+responseline_ID+"";
		int C_RfQResponseLineQty_ID = DB.getSQLValue(null,sql);
		MRfQResponseLineQtyExt rfqResLQ=new MRfQResponseLineQtyExt(Env.getCtx(),C_RfQResponseLineQty_ID,null);
		MProduct mp=new MProduct(Env.getCtx(),rfqL.getM_Product_ID(),null);

		String aa="";
		
        aa=String.valueOf(rfqL.getLine());
        Label lineLabel=new Label(aa);
        productColRow.appendCellChild(lineLabel,1);
    
        aa=String.valueOf(mp.getValue());
        productColRow.appendCellChild(new Label(aa),2);
        
        aa=String.valueOf(mp.getName());
        productColRow.appendCellChild(new Label(aa),3);
        
        MUOM uom=new MUOM(Env.getCtx(),mp.getC_UOM_ID(),null);
        aa=String.valueOf(uom.getUOMSymbol());
        Label t = new Label(aa);
        t.setStyle("text-align: center");
        productColRow.appendCellChild(t,1);
               
        Textbox descriptnline = new Textbox();
        descriptnline.setMultiline(true);
        productColRow.appendCellChild(descriptnline,2);
		descriptnline.setStyle("width:98%;left:10%");	
               
        Textbox ManufacturerField = new Textbox();
        //productColRow.appendCellChild(ManufacturerField,2);
        ZKUpdateUtil.setWidth(ManufacturerField, "100%");
        
        if(rfqResLQ.getManufacturer() != null) {
        	ManufacturerField.setValue(rfqResLQ.getManufacturer());
        }
        
        Textbox BrandField = new Textbox();
        productColRow.appendCellChild(BrandField,2);
        ZKUpdateUtil.setWidth(BrandField, "100%");
        
        if(rfqResLQ.getBrand() != null) {
        	BrandField.setValue(rfqResLQ.getBrand());
        }
        
        Textbox OriginField = new Textbox();
        //productColRow.appendCellChild(OriginField,2);
        ZKUpdateUtil.setWidth(OriginField, "100%");
        
        if(rfqResLQ.getOrigin() != null) {
        	OriginField.setValue(rfqResLQ.getOrigin());
        }
     
        WNumberEditor RfqQtyField = new WNumberEditor("RfqQtyField", false, false,true, DisplayType.Quantity, "");
        productColRow.appendCellChild(RfqQtyField.getComponent(),2);
        ZKUpdateUtil.setWidth(RfqQtyField.getComponent(), "100%");
        RfqQtyField.setReadWrite(false);
        sql ="select C_RfQLineQty_ID from C_RfQLineQty where C_RfQLine_ID = "+rfqResL.getC_RfQLine_ID()+"";
		int C_RfQLineQty_ID = DB.getSQLValue(null,sql);
		MRfQLineQty LineQty=new MRfQLineQty(Env.getCtx(),C_RfQLineQty_ID,null);
		RfqQtyField.setValue(""+LineQty.getQty());
        
        WNumberEditor AvlQtyField = new WNumberEditor("AvlQtyField", false, false,true, DisplayType.Quantity, "");
        productColRow.appendCellChild(AvlQtyField.getComponent(),2);
        ZKUpdateUtil.setWidth(AvlQtyField.getComponent(), "100%");
        BigDecimal getavalqty = getavalqty(rfqL.getM_Product_ID(),0,0,rfqRes.getAD_Org_ID()  );
        AvlQtyField.setReadWrite(false);
        AvlQtyField.setValue(""+getavalqty);
        
        WNumberEditor QuotationQtyField = new WNumberEditor("QuotationQtyField", false, false,true, DisplayType.Quantity, "");
        productColRow.appendCellChild(QuotationQtyField.getComponent(),2);
        ZKUpdateUtil.setWidth(QuotationQtyField.getComponent(), "100%");
        QuotationQtyField.addValueChangeListener(this);
        QuotationQtyField.setValue(""+LineQty.getQty());
        
        if(rfqResLQ.getQuotationQty() != null && rfqResLQ.getQuotationQty().compareTo(Env.ZERO) ==1) {
        	QuotationQtyField.setValue(""+rfqResLQ.getQuotationQty());
        }
                
		WNumberEditor rfqPrice = new WNumberEditor("rfqPrice", false, false, true, DisplayType.CostPrice, "");
		rfqPrice.setValue(rfqResLQ.getPriceActual());
		rfqPrice.setReadWrite(true);
		productColRow.appendCellChild(rfqPrice.getComponent(),2);
		rfqPrice.addValueChangeListener(this);
		
		WNumberEditor NegotiatePricef = new WNumberEditor("NegotiatePrice", false, false, true, DisplayType.CostPrice, "");
		NegotiatePricef.setValue(rfqResLQ.getNegotiatePrice());
		NegotiatePricef.setReadWrite(true);
		productColRow.appendCellChild(NegotiatePricef.getComponent(),2);
		NegotiatePricef.addValueChangeListener(this);
		
		/*
		 * Listbox taxField = new Listbox(); taxField.setRows(1);
		 * taxField.setMold("select"); KeyNamePair[] taxKeyNamePair= getTax(); for (int
		 * i = 0; i < taxKeyNamePair.length; i++) {
		 * taxField.appendItem(taxKeyNamePair[i].getName(), taxKeyNamePair[i]);
		 * 
		 * if(taxKeyNamePair[i].getKey() > 0 && taxKeyNamePair[i].getKey() ==
		 * rfqResLQ.getC_Tax_ID() ) { taxField.setSelectedIndex(i);
		 * 
		 * } } productColRow.appendCellChild(taxField,2);
		 * taxField.addActionListener(this); ZKUpdateUtil.setWidth(taxField, "100%");
		 */
		Listbox VDSTypeField = new Listbox();
		VDSTypeField.setRows(1);
		VDSTypeField.setMold("select");
		VDSTypeField.setName("time");
		KeyNamePair[] timePair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(1, "VDS Including"));
		list1.add(new KeyNamePair(2, "VDS Excluding"));
		list1.add(new KeyNamePair(3, "VDS Exempted"));
        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
        timePair=retValue1;
		for (int i = 0; i < timePair.length; i++)
		{
			VDSTypeField.appendItem(timePair[i].getName(), timePair[i]);
		}
//		for (int i = 0; i < timePair.length; i++)
//		{
//			VDSTypeField.appendItem(timePair[i].getName(), timePair[i]);
//		}
		if(rfqResLQ.getVDSexcluding()==true && timePair[1].getKey()==2) 
		{
			VDSTypeField.setSelectedIndex(2);				
		}
		if(rfqResLQ.getVDSIncluding()==true && timePair[0].getKey()==1)
		{
			VDSTypeField.setSelectedIndex(1);				
		}
		if(rfqResLQ.getVDSexempted()==true && timePair[2].getKey()==3) 
		{
			VDSTypeField.setSelectedIndex(3);				
		}
		productColRow.appendCellChild(VDSTypeField,1);
		
		Listbox TariffRateTypeField = new Listbox();
		TariffRateTypeField.setRows(1);
		TariffRateTypeField.setMold("select");
		TariffRateTypeField.setName("time");
		KeyNamePair[] timePair2 = null ;
		ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
		list2.add (new KeyNamePair(1, "No"));
		list2.add(new KeyNamePair(2, "Yes"));
        KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
        list2.toArray(retValue2);
        timePair2=retValue2;
		for (int i = 0; i < timePair2.length; i++)
		{
			TariffRateTypeField.appendItem(timePair2[i].getName(), timePair2[i]);
			if(rfqResLQ.isTariffRate()==true) {
				TariffRateTypeField.setSelectedIndex(2);				
			}
		}
		productColRow.appendCellChild(TariffRateTypeField,1);
		
		Listbox VATRateTypeField = new Listbox();
		VATRateTypeField.setRows(1);
		VATRateTypeField.setMold("select");
		VATRateTypeField.setName("type");
		KeyNamePair[] locationKeyNamePair = getVAT_Rate();
		VATRateTypeField.setRows(1);
		VATRateTypeField.setMold("select");
		//VATRateTypeField.setWidth("98%");
		ZKUpdateUtil.setWidth(VATRateTypeField, "100%");
		for (int i = 0; i < locationKeyNamePair.length; i++)
		{
			VATRateTypeField.appendItem(locationKeyNamePair[i].getName(), locationKeyNamePair[i]);
			if (rfqResLQ.getVATRate() != null && !rfqResLQ.getVATRate().trim().isEmpty()) {
				if(rfqResLQ.getVATRate().compareTo(locationKeyNamePair[i].getName())==0) {
					VATRateTypeField.setSelectedIndex(i);				
				}
			}
			
			
			
			/*
			 * if(locationKeyNamePair[i].getKey() > 0 ) { location_ID =
			 * rfqRes.getDelivery_Place_ID(); VATRateTypeField.setSelectedIndex(i); }
			 */
		}
		VATRateTypeField.setEnabled(true);
		VATRateTypeField.addActionListener(this);
		productColRow.appendCellChild(VATRateTypeField,1);
		
		WNumberEditor SDRate = new WNumberEditor("SDRate", false, false,true, DisplayType.Amount, "");
		SDRate.setValue(rfqResLQ.getSupplementaryDuty());
		//SDRate.addValueChangeListener(this);
		productColRow.appendCellChild(SDRate.getComponent(),1);
		SDRate.setReadWrite(true);
		
		Listbox TDSTypeField = new Listbox();
		TDSTypeField.setRows(1);
		TDSTypeField.setMold("select");
		TDSTypeField.setName("time");
		KeyNamePair[] timePair3 = null ;
		ArrayList<KeyNamePair> list3 = new ArrayList<KeyNamePair>();
		list3.add (new KeyNamePair(1, "TDS Including"));
		list3.add(new KeyNamePair(2, "TDS Excluding"));
		list3.add(new KeyNamePair(3, "TDS Exempted"));
        KeyNamePair[] retValue3 = new KeyNamePair[list3.size()];
        list3.toArray(retValue3);
        timePair3=retValue3;
		for (int i = 0; i < timePair3.length; i++)
		{
			TDSTypeField.appendItem(timePair3[i].getName(), timePair3[i]);
			
		}
//		for (int i = 0; i < timePair3.length; i++)
//		{
//			TDSTypeField.appendItem(timePair3[i].getName(), timePair3[i]);
//			
//		}
		if(rfqResLQ.getTDSexcluding()==true && timePair3[1].getKey()==2) {
			TDSTypeField.setSelectedIndex(2);				
		}
		if(rfqResLQ.getTDSIncluding()==true && timePair3[0].getKey()==1) {
			TDSTypeField.setSelectedIndex(1);				
		}
		if(rfqResLQ.getTDSexempted()==true && timePair3[2].getKey()==3) {
			TDSTypeField.setSelectedIndex(3);				
		}
		productColRow.appendCellChild(TDSTypeField,1);
		
		
		
		WNumberEditor taxamtPrice = new WNumberEditor("taxamtPrice", false, false,true, DisplayType.Amount, "");
		taxamtPrice.setValue(Env.ZERO);
		taxamtPrice.addValueChangeListener(this);
		//productColRow.appendCellChild(taxamtPrice.getComponent(),2);
		taxamtPrice.setReadWrite(false);
		
		WNumberEditor totalAmtfiled = new WNumberEditor("totalAmtfiled", false, false,true, DisplayType.Amount, "");
		totalAmtfiled.setValue(Env.ZERO);
		totalAmtfiled.addValueChangeListener(this);
		productColRow.appendCellChild(totalAmtfiled.getComponent(),2);
		totalAmtfiled.setReadWrite(false);
		
		Checkbox winnerf = new Checkbox();
		winnerf.setSelected(false);
		winnerf.setEnabled(true);
		//winnerf.addActionListener(this);
		//productColRow.appendCellChild(winnerf,2);
		
		if(rfqResL.isSelectedWinner()) {
			winnerf.setSelected(true);
		}
				
		line.add(rfqResLQ.getC_RfQResponseLineQty_ID());//0
		line.add(rfqPrice);
		line.add(responseline_ID);
		line.add(ManufacturerField);
		line.add(BrandField);
		line.add(OriginField);
		line.add(RfqQtyField);
		line.add(AvlQtyField);
		line.add(QuotationQtyField);
		line.add(VDSTypeField);
		line.add(taxamtPrice);
		line.add(totalAmtfiled);//11
		
		line.add(rfqL.getM_Product_ID());
		line.add(rfqRes.getAD_Org_ID());
				
		line.add(descriptnline); //14
		line.add(NegotiatePricef); //15
		
		line.add(winnerf); //16
		line.add(TariffRateTypeField);
		line.add(VATRateTypeField);
		line.add(TDSTypeField);
		line.add(SDRate);//20
		
		RFQResponseLQ_List.add(line);
		
		m_changeList.add(0);
		
	}	//	addDisplay
	
	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */

	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if (source instanceof Checkbox || source instanceof Radio)
		{
			enableOK();
		}	//	JCheckBox or JRadioButton
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	 						
			//boolean ischeck = ischeck();			
			//if(ischeck )
			//2025-10-15 added by shanzida
//			if (location_ID <= 0 || supplier_status == null ) {
//				FDialog.error(m_WindowNo, this, "Error", "Please Select Supplier Status.");
//				return;
//			}
			//System.out.println("DEBUG - location_ID = " + location_ID);
			//System.out.println("DEBUG - supplier_status = '" + supplier_status + "'");
			if (location_ID <= 0 || supplier_status == null || supplier_status.trim().isEmpty() || "null".equalsIgnoreCase(supplier_status)) {
			    FDialog.error(m_WindowNo, this, "Error", "Please Select Supplier Status.");
			    return;
			}

			for (int i = 0; i < RFQResponseLQ_List.size(); i++)
			{
				Vector line=(Vector)RFQResponseLQ_List.get(i);
				Listbox VATRateTypeField = (Listbox) line.get(18);
				ListItem VATRateTypeitem = VATRateTypeField.getSelectedItem();
				Object VATRateFieldvalue =null;
				KeyNamePair VATRateFieldKeyNamePair = null;
				String VATRateType=null; 
				if (VATRateTypeitem != null)
				{
					VATRateFieldKeyNamePair = (KeyNamePair)VATRateTypeitem.getValue();
					VATRateFieldvalue= VATRateFieldKeyNamePair.getName();
					VATRateType = String.valueOf( VATRateFieldvalue+"");
				}
				if (VATRateTypeitem == null || VATRateFieldvalue == null || VATRateType.trim().isEmpty() || "null".equalsIgnoreCase(VATRateType)) {
				    FDialog.error(m_WindowNo, this, "Error", "Please Select VAT Rate.");
				    return;
				}

			
			}
			//2025-10-15
			save_RfqResponsePrice();
		}	
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			dispose();
		}
		if (source instanceof Listbox)
		{
			
			if(source==ERPpayTermField) {
				ListItem listitem = ERPpayTermField.getSelectedItem();
				Object morderFieldvalue =null;
				KeyNamePair morderFieldKeyNamePair = null;
				C_PaymentTerm_ID = 0;
				if (listitem != null)
				{
					morderFieldKeyNamePair = (KeyNamePair)listitem.getValue();
					morderFieldvalue= morderFieldKeyNamePair.getKey();
					C_PaymentTerm_ID= Integer.valueOf( morderFieldvalue+"").intValue();
				}
				
			}
			else if(source==PaymentRuleField) {
				
				ListItem listitem = PaymentRuleField.getSelectedItem();
				Object morderFieldvalue =null;
				KeyNamePair morderFieldKeyNamePair = null;
				PaymentRuleField_refList_ID = 0;
				if (listitem != null)
				{
					morderFieldKeyNamePair = (KeyNamePair)listitem.getValue();
					morderFieldvalue= morderFieldKeyNamePair.getKey();
					PaymentRuleField_refList_ID= Integer.valueOf( morderFieldvalue+"").intValue();
				}
				
			}
			else if (source == locationField)
			{
				location_ID=0;
				ListItem listitemWareHouse = locationField.getSelectedItem();
				KeyNamePair wareHouseFieldKeyNamePair = null;
				Object wareHouseFieldvalue=null;
				
				if (listitemWareHouse != null)
				{
					wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
					wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
					location_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
					wareHouseFieldvalue= wareHouseFieldKeyNamePair.getName();
					supplier_status=String.valueOf( wareHouseFieldvalue+"");
				}
			}
			else {
				for (int i = 0; i < RFQResponseLQ_List.size(); i++)
				{
					Vector line=(Vector)RFQResponseLQ_List.get(i);
					int responseLineQty_ID=(Integer)line.get(0);
					WNumberEditor priceEditor=(WNumberEditor)line.get(1);	
					BigDecimal price=(BigDecimal)(priceEditor.getValue());
					
					WNumberEditor qqtyEditor=(WNumberEditor)line.get(8);	
					BigDecimal qqty=(BigDecimal)(qqtyEditor.getValue());
					
					WNumberEditor tfield=(WNumberEditor)line.get(11);	
					
					Listbox taxField = (Listbox) line.get(9);
					ListItem listitem = taxField.getSelectedItem();
					int tax_ID=0;
					Object morderFieldvalue =null;
					KeyNamePair morderFieldKeyNamePair = null;
					if (listitem != null)
					{
						morderFieldKeyNamePair = (KeyNamePair)listitem.getValue();
						morderFieldvalue= morderFieldKeyNamePair.getKey();
						tax_ID = Integer.valueOf( morderFieldvalue+"").intValue();
					}
					
					BigDecimal dbvatfromproduct = getTaxRate(tax_ID);
					BigDecimal persent=new BigDecimal(100);
					persent= dbvatfromproduct.divide(persent).setScale(10, BigDecimal.ROUND_HALF_UP);
					BigDecimal tvat=Env.ZERO;
					BigDecimal newup = qqty.multiply(price);
					if(dbvatfromproduct!=null) {
						tvat=newup.multiply(persent);
						tvat=tvat.setScale(2, RoundingMode.HALF_UP);
					}
					tfield.setValue(newup.add(tvat));
					
					WNumberEditor tamtfield = (WNumberEditor)line.get(10);
					tamtfield.setValue(tvat);
									
				}			
				updateTotalPrice();
			}
		}				
	}
	

	String contractNo="";
	String docstatus="";
	int c_bpartner_ID=0;
	Date datestart=null;
	Date datefinish=null;
	int C_RFQ_ID=0;
	int C_rfqresponse_ID=0;
	String approved="";
	
	int C_rfq_ID=0;

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		boolean OK = false;
		confirmPanel.setEnabled("Ok", true);
	}
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	private void save_RfqResponsePrice( ) 
	{
		try {
			isupdated = false;
			boolean isCommit = true;
			boolean isProcessed = false;
			try {
				
				trx = null;
				trx = Trx.get(Trx.createTrxName("saveResponseLineQty"), true);
				trx.start();

				if (trx.isActive()) {
					set_TrxName(trx.getTrxName());
				} else { // Transaction is not active
					info = info + "<font color=red>Error :Transaction: " + get_TrxName()
							+ " is unable to Active.Please try again after 5 Minutes.</font>";
					if (trx != null) {
						trx.close();
						set_TrxName(null);
					}
					FDialog.info(m_WindowNo, this, info + "<br>" + "Price Not Save");
					return;
				}
				if (trx.isActive()) {
					if (isCommit) {
						for (int i = 0; i < RFQResponseLQ_List.size(); i++)
						{
							Vector line=(Vector)RFQResponseLQ_List.get(i);
							int responseLineQty_ID=(Integer)line.get(0);
							WNumberEditor priceEditor=(WNumberEditor)line.get(1);	
							BigDecimal price=(BigDecimal)(priceEditor.getValue());
							BigDecimal quotedprice=(BigDecimal)(priceEditor.getValue());
							
							WNumberEditor priceEditor2=(WNumberEditor)line.get(15);
							BigDecimal negoprice=(BigDecimal)(priceEditor2.getValue());
							
							if(negoprice != null && negoprice.compareTo(Env.ZERO) > 0 ) {
								price = negoprice;			
							}
							
							WNumberEditor qqtyEditor=(WNumberEditor)line.get(8);	
							BigDecimal qqty=(BigDecimal)(qqtyEditor.getValue());
							
							WNumberEditor tfield=(WNumberEditor)line.get(11);	
							
							
							
							WNumberEditor avlqtyEditor=(WNumberEditor)line.get(7);	
							BigDecimal avlqty=(BigDecimal)(avlqtyEditor.getValue());
							
							WNumberEditor rfqqtyEditor=(WNumberEditor)line.get(6);	
							BigDecimal rfqqty=(BigDecimal)(rfqqtyEditor.getValue());
														
							Textbox manufacturerf = (Textbox) line.get(3);	
							String manufacturer = ""+manufacturerf.getValue();
							
							Textbox brandf = (Textbox) line.get(4);	
							String brand = ""+brandf.getValue();
							
							Textbox originf = (Textbox) line.get(5);	
							String origin = ""+originf.getValue();
							
							Textbox descF = (Textbox) line.get(14);	
							String desc = ""+descF.getValue();
							
							WNumberEditor TaxAmtf =(WNumberEditor)line.get(10);	
							BigDecimal TaxAmt = (BigDecimal) TaxAmtf.getValue();
							
							WNumberEditor TotalAmtf =(WNumberEditor)line.get(11);	
							BigDecimal TotalAmt = (BigDecimal) TotalAmtf.getValue();
							
							WNumberEditor SDRatee =(WNumberEditor)line.get(20);
							BigDecimal SDRate = (BigDecimal) SDRatee.getValue();
							
							
							MRfQResponseLineQtyExt resLQ=new MRfQResponseLineQtyExt(Env.getCtx(),responseLineQty_ID,get_TrxName());
							resLQ.setPrice(price); 
							
							//===============
							resLQ.setQuotationQty(qqty);
							resLQ.setQtyAvailable(avlqty);
							if(manufacturer != null)
								resLQ.setManufacturer(manufacturer);
							if(brand != null)
								resLQ.setBrand(brand);
							if(origin != null)
								resLQ.setOrigin(origin);
							resLQ.setTaxAmt(TaxAmt);
							resLQ.setTotalAmt(TotalAmt);		
							resLQ.setRFQQty(rfqqty);
							
							if(resLQ.getPriceActual() == null || 
									(resLQ.getPriceActual().compareTo(Env.ZERO) <= 0  && quotedprice.compareTo(Env.ZERO) == 1 ) )
								resLQ.setPriceActual(quotedprice);
							
							Listbox VATRateTypeField = (Listbox) line.get(18);
							ListItem VATRateTypeitem = VATRateTypeField.getSelectedItem();
							Object VATRateFieldvalue =null;
							KeyNamePair VATRateFieldKeyNamePair = null;
							String VATRateType=null; 
							if (VATRateTypeitem != null)
							{
								VATRateFieldKeyNamePair = (KeyNamePair)VATRateTypeitem.getValue();
								VATRateFieldvalue= VATRateFieldKeyNamePair.getName();
								VATRateType = String.valueOf( VATRateFieldvalue+"");
							}
							
							Listbox TariffRateTypeField = (Listbox) line.get(17);
							ListItem TariffRateTypeitem = TariffRateTypeField.getSelectedItem();
							Object TariffRateFieldvalue =null;
							KeyNamePair TariffRateFieldKeyNamePair = null;
							String TariffRateType=null; 
							if (TariffRateTypeitem != null)
							{
								TariffRateFieldKeyNamePair = (KeyNamePair)TariffRateTypeitem.getValue();
								TariffRateFieldvalue= TariffRateFieldKeyNamePair.getName();
								TariffRateType = String.valueOf( TariffRateFieldvalue+"");
							}
							
							Listbox TDSTypeField = (Listbox) line.get(19);
							ListItem TDSTypeitem = TDSTypeField.getSelectedItem();
							Object TDSFieldvalue =null;
							KeyNamePair TDSFieldKeyNamePair = null;
							String TDSType=null; 
							if (TDSTypeitem != null)
							{
								TDSFieldKeyNamePair = (KeyNamePair)TDSTypeitem.getValue();
								TDSFieldvalue= TDSFieldKeyNamePair.getName();
								TDSType = String.valueOf( TDSFieldvalue+"");
							}
							
							
							Listbox taxField = (Listbox) line.get(9);
							ListItem listitem = taxField.getSelectedItem();
							int tax_ID=0;
							Object morderFieldvalue =null;
							KeyNamePair morderFieldKeyNamePair = null;
							String VDSType=null; 
							if (listitem != null)
							{
								morderFieldKeyNamePair = (KeyNamePair)listitem.getValue();
								morderFieldvalue= morderFieldKeyNamePair.getName();
								VDSType = String.valueOf( morderFieldvalue+"");
							}
							if(tax_ID > 0)
								resLQ.setC_Tax_ID(tax_ID);
							if(VDSType!=null) {
								if(VDSType.compareTo("VDS Including")==0) {
									resLQ.setVDSIncluding(true);
								}
								if(VDSType.compareTo("VDS Excluding")==0) {
									resLQ.setVDSexcluding(true);
								}
								if(VDSType.compareTo("VDS Exempted")==0) {
									resLQ.setVDSexempted(true);
								}
							}
							if(TDSType!=null) {
								if(TDSType.compareTo("TDS Including")==0) {
									resLQ.setTDSIncluding(true);
								}
								if(TDSType.compareTo("TDS Excluding")==0) {
									resLQ.setTDSexcluding(true);
								}
								if(TDSType.compareTo("TDS Exempted")==0) {
									resLQ.setTDSexempted(true);
								}
							}
							if(TariffRateType!=null) {
								if(TariffRateType.compareTo("Yes")==0) {
									resLQ.setIsTariffRate(true);
								}
							}
							if(VATRateType!=null && VATRateType.length()>1) {
								resLQ.setVATRate(VATRateType);
							}
//							else {
//								//resLQ.setVATRate(null);//2025-10-14
//								FDialog.error(m_WindowNo, this, "Error", "Please Select VAT Rate.");
//								dispose();
//								return;
//							}

							resLQ.setNegotiatePrice(negoprice);							
							resLQ.setDescription(desc);
							resLQ.setSupplementaryDuty(SDRate);
														
							//=================
							
							int changeNo = (Integer) m_changeList.get(i);
							if(changeNo ==  1 ) {
								//getInformation of last po 
								
								int product_ID=(Integer)line.get(12);
								int Org_ID = (Integer)line.get(13);
								Vector lastPoInfo = getlastPoInfo(product_ID,Org_ID );
								   		
								if(lastPoInfo.size() > 0) {
									int c_order_id = (Integer)lastPoInfo.get(0);
									int c_orderline_id = (Integer)lastPoInfo.get(1);
									Timestamp dateordered = (Timestamp)lastPoInfo.get(2);
									BigDecimal qtyordered =  (BigDecimal)lastPoInfo.get(3);							
									BigDecimal priceentered =  (BigDecimal)lastPoInfo.get(4);
									BigDecimal linenetamt =  (BigDecimal)lastPoInfo.get(5);
									int c_bpartner_id = (Integer)lastPoInfo.get(6);
									
									resLQ.setLastC_Order_ID(c_order_id);
									resLQ.setLastC_OrderLine_ID(c_orderline_id);
									resLQ.setLastPODate(dateordered);
									resLQ.setLastPOQty(qtyordered);
									resLQ.setLastPOTotalPrice(linenetamt);
									resLQ.setLastPOUnitPrice(priceentered);
									resLQ.setLastPOVendor_ID(c_bpartner_id);
								}
																
							} 
																					
							if(!resLQ.save()) {
								isCommit = false;
								info= "Price not updated.";
							}else {
								int responseLine_ID=(Integer)line.get(2);							
								MRfQResponseLine rfqResL=new MRfQResponseLine(Env.getCtx(),responseLine_ID, get_TrxName() );
							
								Checkbox cb = (Checkbox) line.get(16);
								if(cb.isSelected()) {
									rfqResL.setIsSelectedWinner(true);
								}
								if(!rfqResL.save()) {
									isCommit = false;
									info= "Winner not saved.";
								}else {
									MRfQResponse rfqRes=new MRfQResponse(Env.getCtx(),rfqResL.getC_RfQResponse_ID(),get_TrxName());
									MRfQ rfq=new MRfQ(Env.getCtx(),rfqRes.getC_RfQ_ID(),get_TrxName());
									MRfQLine rfqL=new MRfQLine(Env.getCtx(),rfqResL.getC_RfQLine_ID(),get_TrxName());
									MProduct mp=new MProduct(Env.getCtx(),rfqL.getM_Product_ID(),get_TrxName());
									
									int T_WinnerHistory_ID = 0;
															
									if(cb.isSelected()) {
																				
										String sql = " select T_WinnerHistory_ID from T_WinnerHistory "
												+ " where "
												+ " C_RfQ_ID = "+rfq.get_ID()
												+ " and C_RfQLine_ID = "+rfqL.get_ID()
												+ " and C_RfQResponse_ID = "+rfqRes.get_ID()
												+ " and C_RfQResponseLine_ID = "+rfqResL.get_ID()
												+ " and C_BPartner_ID = "+rfqRes.getC_BPartner_ID()
												+ " and AD_User_ID = "+Env.getAD_User_ID(Env.getCtx())
												+ " and to_char(DateTrx,'YYYY-MM-DD') = to_char('"+new Timestamp(System.currentTimeMillis())+"'::date,'YYYY-MM-DD') "
												+ " and M_Product_ID = "+mp.get_ID()
												+ "";
												
										T_WinnerHistory_ID = DB.getSQLValue(get_TrxName(), sql)	;	
										if(T_WinnerHistory_ID <= 0)
											T_WinnerHistory_ID=0;
										
										X_T_WinnerHistory wnhistory = new X_T_WinnerHistory(Env.getCtx(), T_WinnerHistory_ID, get_TrxName());
										
										wnhistory.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
										wnhistory.setM_Product_ID(mp.get_ID());
										wnhistory.setC_RfQ_ID(rfq.get_ID());
										wnhistory.setC_RfQLine_ID(rfqL.get_ID());
										wnhistory.setC_RfQResponse_ID(rfqRes.get_ID());
										wnhistory.setC_RfQResponseLine_ID(rfqResL.get_ID());
										wnhistory.setDateTrx(new Timestamp(System.currentTimeMillis()));
										wnhistory.setIsSelectedWinner(true);
										wnhistory.setC_BPartner_ID(rfqRes.getC_BPartner_ID());
										
										wnhistory.setDescription(desc);
										
										if(!wnhistory.save()) {
											isCommit = false;
											info= "Winner History not saved.";
										}	
									}
								}
							}
						}
						
						if(isCommit) {
							
							//============= header 
							String quotationref = ""+QuotationField.getValue();
							String warranty = ""+WarrantyField.getValue();
							Timestamp responsedate = (Timestamp) responseDateField.getValue();
							
							BigDecimal deliveryDays  = (BigDecimal)deliveryDaysField.getValue();
							int ddays = 0;
							if(deliveryDays != null)
							  ddays = deliveryDays.intValue();
																							
							MRfQResponseExt rfqRes=new MRfQResponseExt(Env.getCtx(),C_rfqresponse_ID,get_TrxName());
							if(quotationref != null)
								rfqRes.setQuotationRef(quotationref);								
							/*
							 * if(location_ID > 0) rfqRes.setDelivery_Place_ID(location_ID);
							 */
							if(supplier_status != null)
								rfqRes.setSupplier_Status(supplier_status);
							
							
							if(warranty != null)
								rfqRes.setWarranty(warranty);
							if(responsedate != null)
								rfqRes.setDateResponse(responsedate);
							rfqRes.setDeliveryDays(ddays);
							rfqRes.setC_PaymentTerm_ID(C_PaymentTerm_ID);
							
							if(PaymentRuleField_refList_ID > 0) {									
								MRefList reflist = new MRefList(Env.getCtx(), PaymentRuleField_refList_ID, null);
								rfqRes.setPaymentRule(reflist.getValue());
							}
							
							if(!rfqRes.save()) {
								isCommit = false;
								info= "RfQ Response not updated.";
							}
							
							//=============  end header 						
						}
					}
					
					if (isCommit) {
						trx.commit();
						isupdated = true;
					} else {
						try {
							isCommit = false;
							trx.rollback();
							//System.out.println("Error");
							FDialog.error(m_WindowNo, "Error", "Document not saved when updated." + info);
						} catch (Exception e1) {
							//System.out.println("trx Rollback Excep" + e1.getMessage());
						}
					}
				}
			} // try
			catch (Exception e) {
				isCommit= false;
				//System.out.println("Document void run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% " + e.getMessage());
				//System.out.println("Excep" + e.getMessage());
				try {
					trx.rollback();
				} catch (Exception e1) {
					//System.out.println("trx Rollback Excep" + e1.getMessage());
				}
				//System.out.println("Transaction has rollbacked");
				info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			} finally {
				if (isCommit == false) {
					FDialog.error(m_WindowNo, "Error", "Request not Save.Please try again. <br> " + info);
				} else {
					//FDialog.info(m_WindowNo, this, "Document updated successfully.");					
				}
				if (trx != null)
					trx.close();
				trx = null;
				//dispose();
			}
		} catch (Exception e1) {
			e1.printStackTrace();
		}
		finally {
			dispose();
		}
	}
	


	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 
	 */
	public void valueChange (ValueChangeEvent e)
	{
		
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();
		
		for (int i = 0; i < RFQResponseLQ_List.size(); i++)
		{
			Vector line=(Vector)RFQResponseLQ_List.get(i);
			int responseLineQty_ID=(Integer)line.get(0);
			WNumberEditor priceEditor=(WNumberEditor)line.get(1);	
			BigDecimal price=(BigDecimal)(priceEditor.getValue());
			
			WNumberEditor qqtyEditor=(WNumberEditor)line.get(8);
			
			if(source  == qqtyEditor ) {
				
				WNumberEditor priceEditor2=(WNumberEditor)line.get(15);
				BigDecimal negoprice=(BigDecimal)(priceEditor2.getValue());
				
				if(negoprice != null && negoprice.compareTo(Env.ZERO) > 0 ) {
					price = negoprice;			
				}
				
				BigDecimal qqty=(BigDecimal)(qqtyEditor.getValue());
				
				WNumberEditor tfield=(WNumberEditor)line.get(11);	
				
				Listbox taxField = (Listbox) line.get(9);
				ListItem listitem = taxField.getSelectedItem();
				int tax_ID=0;
				Object morderFieldvalue =null;
				KeyNamePair morderFieldKeyNamePair = null;
				if (listitem != null)
				{
					morderFieldKeyNamePair = (KeyNamePair)listitem.getValue();
					morderFieldvalue= morderFieldKeyNamePair.getKey();
					tax_ID = Integer.valueOf( morderFieldvalue+"").intValue();
				}
				
				BigDecimal dbvatfromproduct = getTaxRate(tax_ID);
				BigDecimal persent=new BigDecimal(100);
				persent= dbvatfromproduct.divide(persent).setScale(10, BigDecimal.ROUND_HALF_UP);
				BigDecimal tvat=Env.ZERO;
				BigDecimal newup = qqty.multiply(price);
				if(dbvatfromproduct!=null) {
					tvat=newup.multiply(persent);
					tvat=tvat.setScale(2, RoundingMode.HALF_UP);
				}
				tfield.setValue(newup.add(tvat));
				
				WNumberEditor tamtfield = (WNumberEditor)line.get(10);
				tamtfield.setValue(tvat);	
				
				m_changeList.set(i, 1);	
			}
		}	
		
		for (int i = 0; i < RFQResponseLQ_List.size(); i++)
		{
			Vector line=(Vector)RFQResponseLQ_List.get(i);
			int responseLineQty_ID=(Integer)line.get(0);
			WNumberEditor priceEditor=(WNumberEditor)line.get(1);
			
			if(source  == priceEditor ) {
				
				WNumberEditor priceEditor2=(WNumberEditor)line.get(15);
				BigDecimal negoprice=(BigDecimal)(priceEditor2.getValue());
				
				BigDecimal price=(BigDecimal)(priceEditor.getValue());
				
				if(negoprice == null || negoprice.compareTo(Env.ZERO) <= 0 ) {
					priceEditor2.setValue(""+price);					
				}
				
				WNumberEditor qqtyEditor=(WNumberEditor)line.get(8);
											
				BigDecimal qqty=(BigDecimal)(qqtyEditor.getValue());
				
				WNumberEditor tfield=(WNumberEditor)line.get(11);	
				
				Listbox taxField = (Listbox) line.get(9);
				ListItem listitem = taxField.getSelectedItem();
				int tax_ID=0;
				Object morderFieldvalue =null;
				KeyNamePair morderFieldKeyNamePair = null;
				if (listitem != null)
				{
					morderFieldKeyNamePair = (KeyNamePair)listitem.getValue();
					morderFieldvalue= morderFieldKeyNamePair.getKey();
					tax_ID = Integer.valueOf( morderFieldvalue+"").intValue();
				}
				
				BigDecimal dbvatfromproduct = getTaxRate(tax_ID);
				BigDecimal persent=new BigDecimal(100);
				persent= dbvatfromproduct.divide(persent).setScale(10, BigDecimal.ROUND_HALF_UP);
				BigDecimal tvat=Env.ZERO;
				BigDecimal newup = qqty.multiply(price);
				if(dbvatfromproduct!=null) {
					tvat=newup.multiply(persent);
					tvat=tvat.setScale(2, RoundingMode.HALF_UP);
				}
				tfield.setValue(newup.add(tvat));
				
				WNumberEditor tamtfield = (WNumberEditor)line.get(10);
				tamtfield.setValue(tvat);
				
				m_changeList.set(i, 1);	
			}
		}	
		
		for (int i = 0; i < RFQResponseLQ_List.size(); i++)
		{
			Vector line=(Vector)RFQResponseLQ_List.get(i);
			int responseLineQty_ID=(Integer)line.get(0);
			WNumberEditor priceEditor=(WNumberEditor)line.get(15);
			
			if(source  == priceEditor ) {
				
				BigDecimal price=(BigDecimal)(priceEditor.getValue());
				
				WNumberEditor qqtyEditor=(WNumberEditor)line.get(8);
											
				BigDecimal qqty=(BigDecimal)(qqtyEditor.getValue());
				
				WNumberEditor tfield=(WNumberEditor)line.get(11);	
				
				Listbox taxField = (Listbox) line.get(9);
				ListItem listitem = taxField.getSelectedItem();
				int tax_ID=0;
				Object morderFieldvalue =null;
				KeyNamePair morderFieldKeyNamePair = null;
				if (listitem != null)
				{
					morderFieldKeyNamePair = (KeyNamePair)listitem.getValue();
					morderFieldvalue= morderFieldKeyNamePair.getKey();
					tax_ID = Integer.valueOf( morderFieldvalue+"").intValue();
				}
				
				BigDecimal dbvatfromproduct = getTaxRate(tax_ID);
				BigDecimal persent=new BigDecimal(100);
				persent= dbvatfromproduct.divide(persent).setScale(10, BigDecimal.ROUND_HALF_UP);
				BigDecimal tvat=Env.ZERO;
				BigDecimal newup = qqty.multiply(price);
				if(dbvatfromproduct!=null) {
					tvat=newup.multiply(persent);
					tvat=tvat.setScale(2, RoundingMode.HALF_UP);
				}
				tfield.setValue(newup.add(tvat));
				
				WNumberEditor tamtfield = (WNumberEditor)line.get(10);
				tamtfield.setValue(tvat);
				
				m_changeList.set(i, 1);	
			}
		}	
		updateTotalPrice();				
	}    
	
		
	/**************************************************************************
	 *  Lock User Interface.
	 *  Called from the Worker before processing
	 *  @param pi process info
	 */
	public void lockUI ()
	{
		Clients.showBusy("Processing...");
	}   //  lockUI

	/**
	 *  Unlock User Interface.
	 *  Called from the Worker when processing is done
	 *  @param pi result of execute ASync call
	 */
	public void unlockUI ()
	{		
		Clients.showBusy(null);
	}   //  unlockUI

	
	/**
	 *  Check if the accounting period is opened/closed
	 */
	private String isPeriodOpen( Timestamp DateTrx ) throws Exception
	{
		String isPeriodOpen="";
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement))
		{
			isPeriodOpen = "Error : PeriodClosed ";			
		}
		return isPeriodOpen;
	}

	public int getStatusID()
	{
		return statusID;
	}
	
	public void setStatusID(int status_id)
	{
		statusID=status_id;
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
	
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}
	
	//============by ayesha
	public boolean getstatus() {
		return isupdated;
	}
	//end
	
	//============by ayesha
	private Label bpartnerLabel = new Label("Business Partner");
	private WTableDirEditor bpartnerSearch = null;
	private Label bpartnerField =  new Label();
	
	private Label addrLabel = new Label("Address");
	private Label addrField =  new Label();
	
	private Label QuotationLabel = new Label("Quotation Ref.");
	Textbox QuotationField = new Textbox();
	
	private Label responseDateLabel=new Label("Response Date");
	private WDateEditor responseDateField = new WDateEditor("responseDate", true, false, true,null);
	
	private Label WarrantyLabel = new Label("Warranty");
	private Textbox WarrantyField = new Textbox();
	
	private Label deliveryDaysLabel = new Label("Delivery Days"); 
	private WNumberEditor deliveryDaysField = new WNumberEditor("deliveryDaysField", false, false, true, DisplayType.Integer, "");

	private Label locationLabel = new Label("Supplier Status");
	private Listbox locationField =  new Listbox();
	int location_ID=0;
	String supplier_status=null;
	
	private Label ERPpayTermLabel = new Label("Payment Term");
	private Listbox ERPpayTermField = new Listbox();
	int C_PaymentTerm_ID =0;
	
	private Label PaymentRuleLabel = new Label("Payment Rule");
	private Listbox PaymentRuleField = new Listbox();
	int PaymentRuleField_refList_ID =0;
		
	private Label TransportationModeLabel = new Label("Transportation Mode");
	private Textbox TransportationModeField = new Textbox();
	
	private Textbox descriptn = new Textbox();
	private Label Desc = new Label("Description");
	
	private void createSelectionPanel ()
	{
		Caption caption = new Caption("RFQ Response Entry");
		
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
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");
				
		MRfQResponseExt rfqRes=new MRfQResponseExt(Env.getCtx(),C_rfqresponse_ID,null);
		MRfQ rfq = new MRfQ(Env.getCtx(), rfqRes.getC_RfQ_ID(), null);
		
		row1.appendCellChild(bpartnerLabel,1);
		bpartnerLabel.setStyle("font-weight:bold");
		row1.appendCellChild(bpartnerField,2);
		bpartnerField.setValue(""+rfqRes.getC_BPartner().getName());
		
		row1.appendCellChild(addrLabel,1);
		addrLabel.setStyle("font-weight:bold");
		row1.appendCellChild(addrField,2);
		addrField.setValue(""+rfqRes.getC_BPartner_Location().getName());
		
		row1.appendCellChild(QuotationLabel,1);
		QuotationLabel.setStyle("font-weight:bold");
		row1.appendCellChild(QuotationField,5);
		ZKUpdateUtil.setWidth(QuotationField, "100%");
		//QuotationField.setMultiline(true);
				
		row1.appendCellChild(responseDateLabel,1);
		responseDateLabel.setStyle("font-weight:bold");
		responseDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		row1.appendCellChild(responseDateField.getComponent(),2);
				
		
		row1 = rows.newRow();		
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");
		
		row1.appendCellChild(WarrantyLabel,1);
		WarrantyLabel.setStyle("font-weight:bold");
		row1.appendCellChild(WarrantyField,2);
		ZKUpdateUtil.setWidth(WarrantyField, "100%");
		
		row1.appendCellChild(deliveryDaysLabel,1);
		deliveryDaysLabel.setStyle("font-weight:bold");
		row1.appendCellChild(deliveryDaysField.getComponent(),2);
		ZKUpdateUtil.setWidth(deliveryDaysField.getComponent(), "100%");
						
		row1.appendCellChild(locationLabel,1);
		//locationLabel.setStyle("font-weight:bold");
		locationLabel.setStyle("font-weight:bold;color: #FB2C36");
		locationField.setRows(1);
		locationField.setMold("select");
		locationField.setName("type");
		KeyNamePair[] locationKeyNamePair = getSupplier_Status();
		locationField.setRows(1);
		locationField.setMold("select");
		//locationField.setWidth("98%");
		ZKUpdateUtil.setWidth(locationField, "100%");
		//2025-10-15 changed by shanzida
		for (int i = 0; i < locationKeyNamePair.length; i++) {
		    KeyNamePair pair = locationKeyNamePair[i];
		    locationField.appendItem(pair.getName(), pair);
		    
		    // Match by name string value
		    if (pair.getKey() > 0 && pair.getName().equals(rfqRes.getSupplier_Status())) {
		        location_ID = pair.getKey(); 
		        locationField.setSelectedIndex(i);
		        supplier_status = pair.getName();
		    }
		}
		//2025-10-15
		/*
		 * for (int i = 0; i < locationKeyNamePair.length; i++) { String
		 * tt=rfqRes.getSupplier_Status();
		 * locationField.appendItem(locationKeyNamePair[i].getName(),
		 * locationKeyNamePair[i]); if(locationKeyNamePair[i].getKey() > 0 &&
		 * locationKeyNamePair[i].getName() == rfqRes.getSupplier_Status()) {
		 * //if(locationKeyNamePair[i].getKey() > 0 && locationKeyNamePair[i].getKey()
		 * == rfqRes.getDelivery_Place_ID()) { //location_ID =
		 * 0;//rfqRes.getDelivery_Place_ID(); location_ID
		 * =0;//rfqRes.getSupplier_Status(); locationField.setSelectedIndex(i); } }
		 */
		
		locationField.setEnabled(true);
		locationField.addActionListener(this);
		row1.appendCellChild(locationField,2);
		
		ERPpayTermLabel.setStyle("font-weight: bold");
		row1.appendCellChild(ERPpayTermLabel,1);
		ERPpayTermField.setRows(1);
		ERPpayTermField.setMold("select");
		KeyNamePair[] ERPpayTermFieldKeyNamePair = getERPpayTermType();
		
		for (int i = 0; i < ERPpayTermFieldKeyNamePair.length; i++)
		{
			ERPpayTermField.appendItem(ERPpayTermFieldKeyNamePair[i].getName(), ERPpayTermFieldKeyNamePair[i]);
			
			if(ERPpayTermFieldKeyNamePair[i].getKey() > 0 && ERPpayTermFieldKeyNamePair[i].getKey() == rfqRes.getC_PaymentTerm_ID()) {
				C_PaymentTerm_ID = rfqRes.getC_PaymentTerm_ID();
				ERPpayTermField.setSelectedIndex(i);				
			}
		}
		row1.appendCellChild(ERPpayTermField,2);
		ERPpayTermField.addActionListener(this);
		ZKUpdateUtil.setWidth(ERPpayTermField, "100%");
		ERPpayTermField.addEventListener(Events.ON_SELECT, this);
		
		row1.appendCellChild(PaymentRuleLabel, 1);
		PaymentRuleField.setRows(1);
		PaymentRuleField.setMold("select");
		KeyNamePair[] PaymentRuleFieldKeyNamePair = getPaymentRuleRef();

		for (int i = 0; i < PaymentRuleFieldKeyNamePair.length; i++) {
			PaymentRuleField.appendItem(PaymentRuleFieldKeyNamePair[i].getName(), PaymentRuleFieldKeyNamePair[i]);
									
			if(PaymentRuleFieldKeyNamePair[i].getKey() > 0  ) {
				MRefList reflist = new MRefList(Env.getCtx(), PaymentRuleFieldKeyNamePair[i].getKey(), null);

				String PaymentRulevalue = ""+reflist.getValue(); 
				if(PaymentRulevalue.equals(rfqRes.getPaymentRule())){				
					PaymentRuleField_refList_ID = PaymentRuleFieldKeyNamePair[i].getKey();
					PaymentRuleField.setSelectedIndex(i);
				 }
			}
		}
		row1.appendCellChild(PaymentRuleField, 2);
		PaymentRuleField.addActionListener(this);
		PaymentRuleField.setEnabled(true);
		ZKUpdateUtil.setWidth(PaymentRuleField, "100%");
		PaymentRuleLabel.setStyle("font-weight: bold");
		
		Label t = new Label();
		//row1.appendCellChild(t, 3);
		
		row1 = rows.newRow();		
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");
		
		row1.appendCellChild(TransportationModeLabel, 2);
		TransportationModeLabel.setStyle("font-weight: bold");
		row1.appendCellChild(TransportationModeField, 2);
		ZKUpdateUtil.setWidth(TransportationModeField, "100%");
				
		Desc.setValue("Remarks");
		Desc.setStyle("font-weight:bold;");
		Desc.setMultiline(true);
		row1.appendCellChild(Desc,1);
		descriptn.setMultiline(true);
		row1.appendCellChild(descriptn,10);
		ZKUpdateUtil.setWidth(descriptn, "100%");				
		
		if(rfqRes != null) {
			
			if(rfqRes.getQuotationRef() != null)
				QuotationField.setValue(""+rfqRes.getQuotationRef());
			if(rfqRes.getDateResponse() != null)
				responseDateField.setValue(rfqRes.getDateResponse());			
			if(rfqRes.getWarranty() != null)
				WarrantyField.setValue(rfqRes.getWarranty());
			if(rfqRes.getDeliveryDays() > 0)  
				deliveryDaysField.setValue(rfqRes.getDeliveryDays() );
			if(rfqRes.getTransportationMode() != null )
				TransportationModeField.setValue(rfqRes.getTransportationMode() );
			if(rfqRes.getDescription() != null )
				descriptn.setValue(rfqRes.getDescription() );
						
		}
		
	}
	
	private KeyNamePair[] getPaymentRuleRef() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select ls.AD_Ref_List_ID, ls.name " 
					+ " from AD_Ref_List ls "
					+ " join AD_Reference ref on(ref.AD_Reference_ID=ls.AD_Reference_ID) "
					+ "  where  ls.AD_Reference_ID= 195 and ls.isactive ='Y' "
					+ " order by ls.name " 
					+ " ";
	
		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getVAT_Rate() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			String sql = " select AD_Ref_List_ID,Name from AD_Ref_List WHERE isActive='Y' and AD_Reference_ID = (select AD_Reference_ID"
					+ " from AD_Reference WHERE name='VAT Rate')";
			return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getSupplier_Status() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			String sql = " select AD_Ref_List_ID,Name from AD_Ref_List WHERE isActive='Y' and AD_Reference_ID = (select AD_Reference_ID"
					+ " from AD_Reference WHERE name='Supplier_Status')";
			return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getERPpayTermType() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			String sql = " Select C_PaymentTerm_ID,name from C_PaymentTerm "
					+ " where ad_client_id="+AD_Client_ID
					+" and isactive = 'Y' "
					+ " order by name ";
			return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getLocation(int AD_Org_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int AD_User_ID=Env.getAD_User_ID(Env.getCtx());

				
		boolean isaccess = false;
		String sql1 = "select User2_ID from T_Location where "
				+ " isactive ='Y' and ad_user_id="+AD_User_ID
				+ " and ad_org_ID = "+AD_Org_ID
				;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try
		{
			pstmt1 = DB.prepareStatement(sql1, null);
			//pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next())
			{
				isaccess=true;
				
			}
			rs1.close();
			pstmt1.close();

		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, "getWarehouses", ex);
		}
		finally
		{
			DB.close(rs1, pstmt1);
			rs1 = null; pstmt1 = null;
		}
		
		String extq="";
		if(isaccess) {
			
			extq=" and C_ElementValue_ID in( select User2_ID  "
					+ "      from  T_Location where  isactive ='Y' "
					+ "and AD_User_ID =    "+AD_User_ID +""
							+ " and ad_org_ID = "+AD_Org_ID+" ) ";
		}
		
		
		String sql = "Select C_ElementValue_ID,name from C_ElementValue \n" + //value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n" + 
				"AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U2' AND ase.AD_Client_ID="+AD_Client_ID+") "
						+ extq;	
					
		return DB.getKeyNamePairs(sql, true);
		
	}	//	getDocType
	
	//==================total panel
	private Label TotalLabel = new Label("Grand Total");
	private Label TotalrateField = new Label();
	private Label TotalQtyField = new Label();
	private Label TotalAmtField = new Label();
	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();
	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalrate = Env.ZERO;
	BigDecimal totalAmt = Env.ZERO;
	BigDecimal totalQty = Env.ZERO;
	
	private void addtotalPanel() {
		
		if (TotalRows != null) {
			TotalRows.getChildren().clear();
		}
		if (TotalRow != null) {
			TotalRow.getChildren().clear();
		}
		if (TotalListPanel != null) {
			TotalListPanel.getChildren().clear();
		}
		grpTotal.getChildren().clear();
		grpTotal.appendChild(TotalListPanel);
		TotalListPanel.appendChild(TotalLayout);
		TotalRow = TotalRows.newRow();
		TotalLabel.setStyle("font-weight: bold");
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 14);
		TotalRow.appendCellChild(TotalAmtField.rightAlign(), 1);
		TotalQtyField.setStyle("font-weight: bold");
		TotalrateField.setStyle("font-weight:bold;");
		TotalAmtField.setStyle("font-weight:bold;");
	}
		
	private KeyNamePair[] getTax()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_tax_ID,name from C_tax "
				+ " where  ad_client_id="+AD_Client_ID
				+" and isactive ='Y' and issalestax ='N' and name not like 'VAT Discount' "
				+ " order by name ";
		return DB.getKeyNamePairs(sql,true);
	}
	
	private BigDecimal getavalqty(int prodID,int attribute_id,int locator_id, int AD_org_ID){
		
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal aval_qty=Env.ZERO;
		
		sql = new StringBuffer("");
		sql.append(
					" SELECT  coalesce(sum(s.qtyonhand),0) AS avlQty"
					+ "   FROM M_StorageOnHand s   "
					+" WHERE  "
						+ " s.M_Product_ID =" + prodID
						+" AND  s.AD_org_ID =" + AD_org_ID 
						//+" AND s.M_Locator_ID = "+ locator_id 
					//	" AND s.M_AttributesetInstance_ID = "+ attribute_id
						);			
		
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(1) != null)
					aval_qty=rs.getBigDecimal(1);
			}
			
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}				

		return aval_qty;
	}
	
	private BigDecimal  getTaxRate(int id){
		BigDecimal dbvat = Env.ZERO;
		StringBuffer sql = new StringBuffer("");	
		sql = new StringBuffer("");
		sql.append("select coalesce(rate,0) from  C_Tax where C_Tax_ID ="+id);
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				dbvat=rs.getBigDecimal(1);
			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}		
		return dbvat;
	}
	
	
	private void updateTotalPrice() {
		
		BigDecimal totalAmt = Env.ZERO;
		
		for (int i = 0; i < RFQResponseLQ_List.size(); i++)
		{
			Vector line=(Vector)RFQResponseLQ_List.get(i);
			int responseLineQty_ID=(Integer)line.get(0);
			WNumberEditor priceEditor=(WNumberEditor)line.get(1);	
			BigDecimal price=(BigDecimal)(priceEditor.getValue());
			
			WNumberEditor priceEditor2=(WNumberEditor)line.get(15);
			BigDecimal negoprice=(BigDecimal)(priceEditor2.getValue());
			
			if(negoprice != null && negoprice.compareTo(Env.ZERO) > 0 ) {
				price = negoprice;			
			}
			
			WNumberEditor qqtyEditor=(WNumberEditor)line.get(8);	
			BigDecimal qqty=(BigDecimal)(qqtyEditor.getValue());
			
			WNumberEditor tfield=(WNumberEditor)line.get(11);	
			
			Listbox taxField = (Listbox) line.get(9);
			ListItem listitem = taxField.getSelectedItem();
			int tax_ID=0;
			Object morderFieldvalue =null;
			KeyNamePair morderFieldKeyNamePair = null;
			if (listitem != null)
			{
				morderFieldKeyNamePair = (KeyNamePair)listitem.getValue();
				morderFieldvalue= morderFieldKeyNamePair.getKey();
				tax_ID = Integer.valueOf( morderFieldvalue+"").intValue();
			}
			
			BigDecimal dbvatfromproduct = getTaxRate(tax_ID);
			BigDecimal persent=new BigDecimal(100);
			persent= dbvatfromproduct.divide(persent).setScale(10, BigDecimal.ROUND_HALF_UP);
			BigDecimal tvat=Env.ZERO;
			BigDecimal newup = qqty.multiply(price);
			if(dbvatfromproduct!=null) {
				tvat=newup.multiply(persent);
				tvat=tvat.setScale(2, RoundingMode.HALF_UP);
			}
			tfield.setValue(newup.add(tvat));
			
			WNumberEditor tamtfield = (WNumberEditor)line.get(10);
			tamtfield.setValue(tvat);
			
			totalAmt = totalAmt.add(newup.add(tvat));
		}
		
		TotalAmtField.setValue(""+df.format(totalAmt));
	}
	
	
	private boolean ischeck() {
				
		for (int i = 0; i < RFQResponseLQ_List.size(); i++)
		{
			Vector line=(Vector)RFQResponseLQ_List.get(i);
			int responseLineQty_ID=(Integer)line.get(0);
			WNumberEditor priceEditor=(WNumberEditor)line.get(1);	
			BigDecimal price=(BigDecimal)(priceEditor.getValue());
			
			WNumberEditor qqtyEditor=(WNumberEditor)line.get(8);	
			BigDecimal qqty=(BigDecimal)(qqtyEditor.getValue());
			
			if(price.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, this, "Error", "Price not found");
				return false;
			}
			if(qqty.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, this, "Error", "Quotation Qty	 not found");
				return false;
			}									
		}
		
		return true;
	}
	
	private Vector getlastPoInfo(int product_ID, int org_ID) {
				
		Vector data = new Vector();
		
		String sql = " select \n"
				+ "		co2.c_order_id ,  co.c_orderline_id, co2.dateordered , co.qtyordered , co.priceentered , co.linenetamt ,cb.c_bpartner_id \n"
				+ "from \n"
				+ "		m_transaction mt \n"
				+ "		join m_inoutline mi on(mi.m_inoutline_id = mt.m_inoutline_id)\n"
				+ "		join m_inout mi2 on(mi.m_inout_id = mi2.m_inout_id)\n"
				+ "		join c_orderline co on(co.c_orderline_id = mi.c_orderline_id)\n"
				+ "		join c_order co2 on(co2.c_order_id = co.c_order_id)\n"
				+ "		join c_bpartner cb on(cb.c_bpartner_id = co2.c_bpartner_id)\n"
				+ "where\n"
				+ "		mt.m_inoutline_id > 0\n"
				+ "		and mt.m_product_id  = "+product_ID+" and mt.ad_org_id = "+org_ID+"\n"
				+ "order by \n"
				+ "		mt.m_transaction_id desc \n"
				+ "		fetch first row only";

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, get_TrxName());
            rs = pstmt.executeQuery();
            while (rs.next()) {
            	data.add(rs.getInt(1));
            	data.add(rs.getInt(2));
            	data.add(rs.getTimestamp(3));
            	data.add(rs.getBigDecimal(4));
            	data.add(rs.getBigDecimal(5));
            	data.add(rs.getBigDecimal(6));
            	data.add(rs.getInt(7));            	           	
            }
        } // try
        catch (SQLException ex)
        {
            throw new DBException(ex);
        }
        finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        } 
		
        return data;
	}
	//end
}
