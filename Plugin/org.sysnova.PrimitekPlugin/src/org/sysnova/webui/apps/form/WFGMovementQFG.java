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
* Susmita
*/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WChosenboxListEditor;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WPAttributeEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProduction;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.model.MUser;
import org.sysnova.model.X_M_ProductionBatch;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.ValueNamePair;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.ListModelList;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;


public class WFGMovementQFG extends CustomViewFormFactory implements IFormController,EventListener,ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WFGMovementQFG.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList numberBox = new ArrayList();
	/**	List of all quantities		*/
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	ArrayList attributeset =new ArrayList();
	/**	List of all products		*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	
	private Label orgLabel = new Label();
	//private Label orgField = new Label();
	//private WEditor moveWarehouseField;
	
	//private Listbox moveWarehouseField = new Listbox();
	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label();

	//private Label locatorToLabel = new Label();
	private Label wareHouseToLabel = new Label();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	
	
	private Label ProCategoryLabel = new Label();
	
	
	////////////////////////////////////////////////////////////////////////
	/** MTab pointer            */
	private GridTab m_mTab = null;
	/** Other parameters   */
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName="KOrgPrdMov"; // 18 Nov 09
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	private ArrayList<WPAttributeEditor>	m_attributesetInsList = new ArrayList<WPAttributeEditor>();
	WPAttributeEditor productAttribute=null;
	GridField m_gridField=null;
    //////////////////////////////////////////////
	private int AD_Org_ID=0;
	private int M_Locator_ID=0;
	private int productCategory_ID=0;
	private int locatorTo_ID=0;
	
	/**	Line Counter				*/
	private int			m_productLine = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/**	List of Availavle Qty quantities		*/
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList	m_locatorList = new ArrayList();
	
	private ArrayList<Textbox>		enterQtyList = new ArrayList<Textbox>();
	private ArrayList<Textbox>		stripQtyList = new ArrayList<Textbox>();
	
	/**	List of Mov Qty quantities		*/
	private ArrayList<Textbox>		m_MovQtyList = new ArrayList<Textbox>();
	private String info="";
	
	private Listbox wareHouseField = new Listbox();

	ArrayList productList =new ArrayList();
	
	ArrayList warehouseToList =new ArrayList();
	ArrayList locatorToList =new ArrayList();
	
	//Grid productLayout = GridFactory.newGridLayout();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	
	Row productRow=null;
	Row productColRow=null;
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouseFrom_id=0;
	int ad_warehouseTo_id=0;
	int transit_WH_ID = 0;
	
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	int statusID=0; //17 june 09
	boolean isSave=false; //12 July 09
	boolean isEntered=false; // 29 July 09
	//String versionNo="v 2.0 2010/06/16"; //16 Jun 10 05.30 PM
	String versionNo="v 2.1 2010/12/23"; // 23 Dec 10 05.25 PM
	int M_Movement_ID=0; // 01 Sep 09
	//private Listbox locatorField1 = new Listbox();//08 Nov 09
	private Label moveWarehouseLabel = new Label();
	//private Listbox moveWarehouseField = new Listbox();

	
	Grid summaryLayout = GridFactory.newGridLayout(); 
	Rows summaryRows = summaryLayout.newRows();
	Row summaryRow=null; 
	private HashMap summaryMap=new HashMap();
	int orgID=0; //11 Aug 09
	
	private Listbox productField = new Listbox();//
	private ArrayList productField_ID_List=new ArrayList();
	Label productLabel=new Label("Product:");
	int old_productCategory_ID=0;
	private Textbox description = new Textbox();
	DecimalFormat df = new DecimalFormat();
	int AD_User_ID = 0;
	int m_locatorfrom_id = 0;
	//private int M_LocatorTo_ID=0;
	private Listbox locatorField = new Listbox();
	//private Listbox locatorToField = new Listbox();
	private Listbox ProCategoryField = new Listbox();
	int AD_Client_ID = 0;
	int M_Product_Category_ID = 0;
	
	//========== Added by Shusmita on 24-01-2018
	private Label bpartnerLabel = new Label("Business Partner");
	private WSearchEditor bpartnerSearch = null;
	private int m_C_BPartner_ID=0;
	
	private Label typeLabel = new Label("Movement Type");
	private Listbox typeField =  new Listbox();
	private int m_type_ID=0;
	private int C_DocType_ID =0;
	
	private int AD_OrgTo_ID=0;
	private Label orgLabelTo = new Label();
	private WTableDirEditor orgField=null;
	private WTableDirEditor orgFieldTo=null;
	/////////////////////////////////////////////////////////////
	private Label wareHousetoLabel = new Label("Warehouse To");
	private Listbox wareHousetoField = new Listbox();
	int m_warehouseTo_ID=0;
	
	private Label locatortoLabel = new Label("Locator To");
	private Listbox locatortoField = new Listbox();
	int m_LocatorTo_ID=0;
	private int print_rec_ID=0;
	
	private Listbox MFGNoField = new Listbox();
	int M_ProductionBatch_ID =0;
	
	//private Listbox ProductionField = new Listbox();
	private Label ProductionLabel = new Label("MFG Order");
	int M_Production_ID =0;
	private WChosenboxListEditor ProductionField = null;
	String productionIDlist = "";
	
	private Checkbox isQAChecked =  new Checkbox();
	private Checkbox allSelectField = new Checkbox();

	//////////////////////////////////////////////////////////////
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	public ADForm getForm() {
	return form;
	}
	
	public WFGMovementQFG()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
			 //17 June 09
			 int StatusID =getStatusID();
			 System.out.println("StatusID::"+StatusID);
			 
			 if(StatusID==0)
			 {
				String sms="Don't Login with * Organization"; 
				FDialog.warn(m_WindowNo,sms, "Error");
				return ;
				 
			 }
			 else{
				 createSelectionPanel();
				 createMainPanel();
			 }

			//	Center
			
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init

	/**
	 * 	Dispose
	 */
	public void dispose()
	{
		if (selectionPanel != null)
			selectionPanel.getChildren().clear();
		
		if (m_selectionList != null)
			m_selectionList.clear();
		
		if(numberBox != null)
			numberBox.clear();
		
		if(enterQtyList != null)
			enterQtyList.clear();
		if(stripQtyList != null)
			stripQtyList.clear();
		
		if (m_productList != null)
			m_productList.clear();
		
		if (m_qtyList != null)
			m_qtyList.clear();
		
		if (m_buttonGroups != null)
			m_buttonGroups.clear();
		
		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();
	}	//	dispose
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		//  Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		
		//  BPartner
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);
		
		
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 3660, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		
		orgFieldTo = new WTableDirEditor ("AD_OrgTo_ID", false, false, true, orgL);
		orgFieldTo.addValueChangeListener(this);
		
		
		//MLookup orgLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 3660, DisplayType.TableDir);
		//orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false, true);
		//orgField.addValueChangeListener(this);
		
		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		 int status_id=0;
		 /*
		 for (int i = 0; i < orgLookup.getSize(); i++)
	     {
         Object obj = orgLookup.getElementAt(i);
         if (obj instanceof KeyNamePair)
         {
         	
             KeyNamePair lookupKNPair = (KeyNamePair) obj;
             int y=lookupKNPair.getKey();
             if(orgLookup.getSize()==2 && y!=-1)
             {
             	AD_Org_ID=lookupKNPair.getKey();
             }
         }
	     }
		 */
		 
		 //if(AD_Org_ID!=0)
		 
		 /*
		 MLookup orgLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 3660, DisplayType.TableDir);
		 orgField = new WSearchEditor("AD_Org_ID", true, false, true, orgLookup);
		 orgField.addValueChangeListener(this);
		 */
		 
		 if(AD_Org_ID!=0)
		 {
				
				status_id=1;
				
		 }
		 else
		 {
			 status_id=0; 
		 }
		 setStatusID(status_id);
		 setOrgID(AD_Org_ID);// 11 Aug 09
		 

		int ref_ID = getref("M_Production Doc"); // 173
		Env.setContext(Env.getCtx(), form.getWindowNo(), "M_ProductionBatch_ID", M_ProductionBatch_ID);
		Env.setContext(Env.getCtx(), form.getWindowNo(), "Warehouse_ID", ad_warehouseFrom_id);
		Env.setContext(Env.getCtx(), form.getWindowNo(), "Locator_ID", m_locatorfrom_id);
		
		String validationcode = "M_Production.isActive ='Y' and  M_Production.M_ProductionBatch_ID = @M_ProductionBatch_ID@ "
				+ "     and M_Production.M_Production_ID  in ("
				+ "   \n"
				+ "	select  mm2.m_production_id\n"
				+ "	 from\n"
				+ "	 	m_movement mm \n"
				+ "	 	join m_movementline mm2 on(mm2.m_movement_id = mm.m_movement_id)\n"
				+ "	 	join m_production mp on (mp.m_production_id = mm2.m_production_id)\n"
				+ "	 	join m_product p on(mm2.m_product_id=p.m_product_id)\n"
				+ "	 	join m_productionbatch mp2 on (mp2.m_productionbatch_id = mm2.m_productionbatch_id) 	\n"
				+ "	where mm2.isactive ='Y'  and mm.m_warehouseto_id = @Warehouse_ID@ \n"
				+ "	  and mm2.m_locatorto_ID = @Locator_ID@  	\n"
				+ " 	\n"
				+ "  "
				+ " ) "
				+ " and M_Production.m_production_ID "
				+ "  in  (\n"
				+ "	select \n"
				+ "		m_production_ID \n"
				+ "	from\n"
				+ "	(\n"
				+ "		select \n"
				+ "			mp.m_production_ID ,coalesce((select coalesce (sum(ms.qtyonhand),0) from m_storageonhand ms\n"
				+ "		where m_locator_id = @Locator_ID@ and m_product_id =  mp.m_product_id and ms.m_attributesetinstance_id = mln.m_attributesetinstance_id),0) avlQty\n"
				+ "		from \n"
				+ "			m_production mp \n"
				+ "			join M_ProductionLine mln on(mln.M_Production_ID = mp.M_Production_ID and mln.M_Product_ID  = mp.m_product_id and movementqty > 0 )\n"
				+ "			join m_product p on(mp.m_product_id=p.m_product_id)\n"
				+ "		where mp.m_productionbatch_id  > 0 and p.M_Product_Category_ID in \n"
				+ "					(\n"
				+ "					  select M_Product_Category_ID from M_Product_Category where name in ('Finished Goods')\n"
				+ "					)\n"
				+ "	) q\n"
				+ "	where avlqty > 0\n"
				+ ")   "
				+"";
		MLookup loginUserL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 3596, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "M_Production_ID", ref_ID, false, validationcode);
		ProductionField = new WChosenboxListEditor("M_Production_ID", false, false, true, loginUserL);
		ProductionField.addValueChangeListener(this);
		 
		
	}   //  dynParameter


	/**************************************************************************
	 * 	Create Selection Panel
	 */
	Checkbox cbVat = new Checkbox();
	private Label isVatLabel = new Label();

	private void createSelectionPanel ()
	{
		orgLabel.setValue("Organization"); //17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Movement Date"));
		wareHouseLabel.setValue("Warehouse From");
		wareHouseToLabel.setValue("Warehouse To");
		locatorLabel.setValue("Location From");
		ProCategoryLabel.setValue("Category");
		isVatLabel.setValue("Is VAT Applicable");

		Caption caption = new Caption("Location Selection"); //01 Aug 09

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
		
		//row1.setSpans("1,1,1,3");

		MOrg Org = new MOrg(Env.getCtx(),AD_Org_ID,null);
		orgField.setValue(AD_Org_ID);//Org.getName());
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),3);
		orgLabel.setStyle("font-weight:bold;");
		ZKUpdateUtil.setWidth(orgField.getComponent(),"100%");
		
		row1.appendCellChild(dateLabel,1);
		dateLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(dateField.getComponent(),3);
		
		ad_warehouseFrom_id=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			
			if(wareHouseKeyNamePair[i].getKey() !=-1)
			{
				int wh_ID=wareHouseKeyNamePair[i].getKey();
				
				if(wh_ID == ad_warehouseFrom_id)
					wareHouseField.setSelectedIndex(i);
			}
		}
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,3);
		wareHouseLabel.setStyle("font-weight:bold;");
		wareHouseField.setWidth("100%");
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		wareHouseField.setEnabled(false);		
		
		//row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getLocators(""+ad_warehouseFrom_id);
		locatorField.setRows(1);
		locatorField.setMold("select");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
			
			if( locatorKeyNamePair.length == 2 && m_locatorfrom_id <= 0 && locatorKeyNamePair[i].getKey() > 0) {
				locatorField.setSelectedIndex(i);
				m_locatorfrom_id= locatorKeyNamePair[i].getKey();
				
			}
		}

		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,3);
		locatorLabel.setStyle("font-weight:bold;");
		/****************Nov7,2016********************/
		locatorField.addEventListener(Events.ON_SELECT, this);
		locatorField.setWidth("100%");
		locatorField.setEnabled(false);
		
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#F0F8FF");
		//row1.setSpans("1,1,1,3");

		AD_User_ID = Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");
		MUser user=new MUser(Env.getCtx(),AD_User_ID,null);
		
		orgLabelTo.setValue("Organization To*");
		//row1.appendCellChild(orgLabelTo,1);
		//row1.appendCellChild(orgFieldTo.getComponent(),2);
		orgLabelTo.setStyle("font-weight:bold;");
		
		Label MFGNoLabel = new Label("MFG Plan");
		MFGNoLabel.setStyle("font-weight: bold");
		KeyNamePair[] keyNamePair = getMFGOrders(ad_warehouseFrom_id, m_locatorfrom_id);
		MFGNoField.setRows(1);
		MFGNoField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++) {
			MFGNoField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		row1.appendCellChild(MFGNoLabel, 1);
		row1.appendCellChild(MFGNoField, 7);
	//	MFGNoField.setStyle("width:170px");
		ZKUpdateUtil.setWidth(MFGNoField,"100%");
		MFGNoField.addEventListener(Events.ON_SELECT, this);
				
		row1.appendCellChild(ProductionLabel,1);
		row1.appendCellChild(ProductionField.getComponent(),3);
		ProductionLabel.setStyle("font-weight:bold;");
		ZKUpdateUtil.setWidth(ProductionField.getComponent(),"100%");
		
		isQAChecked.setSelected(true);
		isQAChecked.setEnabled(false);
				
		Label t =new Label();
		t.setValue("QC Pass"); //QA Checked
		t.setStyle("font-weight:bold;");
		row1.appendCellChild(t,1);
		row1.appendCellChild(isQAChecked,3);
				
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#E6E6FA");
		
		row1.appendCellChild(wareHousetoLabel,1);
		KeyNamePair[] wareHouseKeytoNamePair = getWareHousesto(""+AD_Org_ID);
		wareHousetoField.setRows(1);
		wareHousetoField.setMold("select");
		
		for (int i = 0; i < wareHouseKeytoNamePair.length; i++)
		{
			wareHousetoField.appendItem(wareHouseKeytoNamePair[i].getName(), wareHouseKeytoNamePair[i]);
			
			if( wareHouseKeytoNamePair.length == 2 && m_warehouseTo_ID <= 0 && wareHouseKeytoNamePair[i].getKey() > 0) {
				wareHousetoField.setSelectedIndex(i);
				m_warehouseTo_ID= wareHouseKeytoNamePair[i].getKey();
				
			}
			
		}
		row1.appendCellChild(wareHousetoField,3);
		wareHousetoLabel.setStyle("font-weight:bold;");
		//wareHousetoField.setWidth("98%");
		ZKUpdateUtil.setWidth(wareHousetoField,"100%");
		wareHousetoField.addEventListener(Events.ON_SELECT, this);
				
		KeyNamePair[] locatortoKeyNamePair = getLocators(""+m_warehouseTo_ID);
		locatortoField.setRows(1);
		locatortoField.setMold("select");
		
		for (int i = 0; i < locatortoKeyNamePair.length; i++)
		{
			locatortoField.appendItem(locatortoKeyNamePair[i].getName(), locatortoKeyNamePair[i]);
			
			if( locatortoKeyNamePair.length == 2 && m_LocatorTo_ID <= 0 && locatortoKeyNamePair[i].getKey() > 0) {
				locatortoField.setSelectedIndex(i);
				m_LocatorTo_ID= locatortoKeyNamePair[i].getKey();				
			}
		}

		row1.appendCellChild(locatortoLabel,1);
		row1.appendCellChild(locatortoField,3);
		locatortoLabel.setStyle("font-weight:bold;");
		locatortoField.addEventListener(Events.ON_SELECT, this);
		//locatortoField.setWidth("98%");
		ZKUpdateUtil.setWidth(locatortoField,"100%");
			
				
		
		
		//row1.setSpans("1,5");
		
	//	row1 = rows.newRow();
	//	row1.setStyle("border-width:0.1px;background:#F0F8FF");
		
		
		Label Desc =new Label();
		Desc.setValue("Description");
		Desc.setStyle("font-weight:bold;");
		Desc.setMultiline(true);
		row1.appendCellChild(Desc,1);
		description.setMultiline(true);
		row1.appendCellChild(description,7);
		description.setStyle("width: 100%;left:0%");
		
		/********add product category***********/

		
		/*******************/
		
		/*
		cbVat.setSelected(false);
		cbVat.setEnabled(true);
		cbVat.addActionListener(this);
		row1.appendChild(isVatLabel);
		isVatLabel.setStyle("font-weight:bold;");
		row1.appendChild(cbVat);
		*/
		
		
		
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel

	
	/*private int LoggedLocatorInfo(int AD_User_ID)
	{
		String sql = ""+
				"";
		
		return 0;
	}*/
	
	

	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,name  FROM  M_Warehouse  " +
					//"WHERE  AD_Org_ID="+AD_Org_ID
					"WHERE  AD_Org_ID="+AD_Org_ID
					+" AND value not like '%Godown%' "
					+" AND name  like '%Quality%'"
					+ " and isintransit ='N' " 
					+" ORDER BY Value";//17 June 09
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHousesto(String orgId)
	{
		boolean isaccess = false;
		String sql1 = "select m_warehouse_id from "
				+ "T_ADwarehouse where  isactive ='Y' and ad_user_id="+AD_User_ID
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
			
			extq=" and M_Warehouse_ID in( select M_Warehouse_ID  "
					+ "      from  T_ADWarehouse where "
					+ " isactive ='Y' and  AD_User_ID =    "+AD_User_ID
					+ " and ad_org_ID = "+AD_Org_ID
					+") ";
		}
		
		String sql = ""
			+"SELECT M_Warehouse_ID,name  FROM  M_Warehouse  " +
					//"WHERE  AD_Org_ID="+AD_Org_ID
					"WHERE  AD_Org_ID="+orgId
					+" AND value not like '%Godown%'"
					+ " and isintransit ='N' "  // 13 June 10
					+extq
					+" ORDER BY Value";//17 June 09
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	
	
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHousesTo(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,name  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+AD_OrgTo_ID
					+" AND value not like '%Godown%'"  // 13 June 10
					+" ORDER BY Value";//17 June 09
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}	//	getWareHouses
	

	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId)
	{
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  M_Warehouse_ID="+wareHouseId
					//+" AND value like '%-RawMaterials%'"
					+" ORDER BY Value";	//17 June 09
			
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getToLocators(String wareHouseId)
	{
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  M_Warehouse_ID="+wareHouseId
					//+" AND value like '%-RawMaterials%'"
					+" and M_Locator_ID != "+m_locatorfrom_id
					+" ORDER BY Value";	//17 June 09
			
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses



	/**
	 * 	Get Array of getCategory
	 *	@return Category
	 */
	private KeyNamePair[] getCategory()
	{
		
		KeyNamePair[] productCategoryPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, ""));
		list.add(new KeyNamePair(1, "All"));
        
		
		String sql = ""
			+"SELECT m_product_category_id,name  FROM  m_product_category  " +
			"WHERE  ad_client_id="+AD_Client_ID
			+" ORDER BY name";
			
		System.out.println("sql"+sql);
		/*return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Product_Category", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);*/
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				list.add(new KeyNamePair(rs.getInt(1), rs.getString(2)));
				
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
		productCategoryPair=retValue;
		
		return productCategoryPair;
		
		
	}	//	getWareHouses

	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		//log.config(": " + m_product);
		form.getChildren().clear();
		
		m_selectionList.clear();
		numberBox.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		warehouseToList.clear();
		locatorToList.clear();
		enterQtyList.clear();
		stripQtyList.clear();
		//attributeset.clear();
		//m_attributesetInsFromList.clear();
		//m_locatorList.clear();
		m_MovQtyList.clear();
		m_attributesetInsList.clear();  //my codde 28 aug aded this line
		summaryMap.clear();
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Products Selection"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		m_productLine=0;
		Object orgFieldValue = orgField.getValue();
		
		if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
		{
			if(AD_Org_ID > 0 )
			{	
				addProductLines();
				confirmPanel.setEnabled("Ok", true);
			}
			else
			{
				confirmPanel.setEnabled("Ok", true);
			}
		}		
		else
		{
			confirmPanel.setEnabled("Ok", true);
		}
	}	//	createMainPanel

	
	public void addProductLines ()
	{
		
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

		if(productListPanel !=null)
		{
			productListPanel.getChildren().clear();
		}
		
		if(summaryRow !=null)
		{
			summaryRow.getChildren().clear();
		}
		
		if(summaryRows !=null)
		{
			summaryRows.getChildren().clear();
		}

		if(enterQtyList != null)
			enterQtyList.clear();
		if(stripQtyList != null)
			stripQtyList.clear();

		productList = getProductListFromProduction(AD_Org_ID, m_locatorfrom_id);
		
		if(productList !=null && productList.size()>0)
		{
			productColRow =productRows.newRow();
			productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
			
			Label t=new Label("SL#");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,1);
			
			/*t=new Label("Select");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,1);*/
			productColRow.appendCellChild(allSelectField,1);
			//allSelectField added by Shanzida 2024-03-03
			allSelectField.setSelected(false);
			allSelectField.setEnabled(true);
			allSelectField.addActionListener(this);
			allSelectField.setText("Select");
			allSelectField.setStyle("font-weight:bold;color:blue");
			
			t=new Label("Production");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,3);
			
			t=new Label("Product Code");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,2);

			t=new Label("Product Name");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,3);
			
			t=new Label("UOM");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,1);
			
			//t=new Label("Pack Size");
			//t.setStyle("font-weight:bold");
			//productColRow.appendCellChild(t);
			
			t=new Label("Attribute");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,3);
			
			t=new Label("Production Qty");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Move Qty");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,2);

			t=new Label("Available Qty");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,2);
			
			t=new Label("QA Released Qty"); //QA Check Qty
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,2);
			
			
			t=new Label("Warehouse To");
			t.setStyle("font-weight:bold");
			//productColRow.appendCellChild(t,3);
			
			t=new Label("Location To");
			t.setStyle("font-weight:bold");
			//productColRow.appendCellChild(t,2);
			
			/*
			t=new Label("Qty");
			t.setStyle("font-weight:bold");
			productColRow.appendChild(t);
			
			
			t=new Label("Strip Qty");
			t.setStyle("font-weight:bold");
			productColRow.appendChild(t);
			*/
			
			t=new Label("QA Release Qty");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,2);
			//productColRow.appendChild(t);
	
			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:250px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			BigDecimal total_AvlQty=Env.ZERO;
			for (int i = 0; i < productList.size(); i++)
			{
				Vector productLine=(Vector)productList.get(i);
				addProductLine(productLine);
					

			}
	
			/*	summaryRow =summaryRows.newRow();
				Label a=new Label("GrandTotal:"+total_AvlQty);
				a.setStyle("color:green;font-size:10pt");
				summaryRow.appendChild(a);
				if(summaryMap !=null && summaryMap.size()>0)
				{	
					summaryRow=summaryRows.newRow();
					t=new Label("Total");
					t.setStyle("font-weight:bold");
					summaryRow.appendChild(t);
					
					Set entries = summaryMap.entrySet();
				    Iterator it = entries.iterator();
				    while (it.hasNext()) 
				    {
				      Map.Entry entry = (Map.Entry) it.next();
				      Vector v1=new Vector();
				      v1=(Vector)entry.getValue();
				      String prodVal=(String)v1.get(0);
				      BigDecimal qty1=(BigDecimal)v1.get(1);
				      summaryRow=summaryRows.newRow();
				      t=new Label(prodVal+"="+qty1+"");
				      t.setStyle("color:blue;font-size:10pt");
				      summaryRow.appendChild(t);
				    }
				}
				productListPanel.appendChild(summaryLayout);*/
			
		}
	}	//	addBOMLines

	
	public ArrayList getProductListWithOutAttribute(int AD_Org_ID,int m_locatorfrom_id)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//int M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");

				sql = new StringBuffer("");
				sql.append(
				"SELECT Distinct "+ 
				" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
				" s.M_Locator_ID, "+// 4
				" sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0)) AS QtyAvailable" + //5  19 Nov 09
				" ,row_number() over(order by p.Value) as row_1" +
				" FROM M_Storage s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" join m_product_category cc  ON (cc.m_product_category_ID=p.m_product_category_ID)"+
				" WHERE " +
				" s.AD_Org_ID="+AD_Org_ID+" AND l.m_warehouse_id="+ ad_warehouseFrom_id+" AND s.AD_Client_ID="+AD_Client_ID+"" +
				" and s.m_locator_id = "+m_locatorfrom_id+"" +
				" and cc.m_product_category_id = "+ M_Product_Category_ID +
				//+ "(  select m_product_category_id "+
				//"from m_product_category where m_product_category_parent_id in " +
				//"( select m_product_category_id from m_product_category  where  name like 'Ice cream FG BOX'  ) )"+		
				 " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID" +
				 " HAVING sum (s.QtyOnHand-s.QtyReserved) > 0" +
				 " order by p.Value" +
				 "");
		
				System.out.println("getProductListWithOutAttribute sql.toString()$$$$$$$$$$$$::"+sql.toString());
				log.fine("InvSQL=" + sql.toString());
					try
					{
						PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
						ResultSet rs = pstmt.executeQuery();
						while (rs.next())
						{
							Vector<Object> line = new Vector<Object>();
						    line.add(new Boolean(false));       //  line0-Selection===================0
							KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
							line.add(pp);                                                //===========line1[product key pair]
							line.add(rs.getBigDecimal(5));      //  3-Qty available    		//================line2[available qty]
							line.add(rs.getInt(6));
							data.add(line);
						}
					rs.close();
					pstmt.close();
				}
				catch (SQLException e)
				{
					log.log(Level.SEVERE, sql.toString(), e);
				}

		//System.out.println("data::"+data);
		return data;
	}

	public ArrayList getProductListALL(int AD_Org_ID,int m_locatorfrom_id)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//int M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");

				sql = new StringBuffer("");
				sql.append(
				"SELECT Distinct "+ 
				" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
				" s.M_Locator_ID, "+// 4
				" sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0)) AS QtyAvailable" + //5  19 Nov 09
				" ,row_number() over(order by p.Value) as row_1" +
				" FROM M_Storage s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" join m_product_category cc  ON (cc.m_product_category_ID=p.m_product_category_ID)"+
				" WHERE " +
				" s.AD_Org_ID="+AD_Org_ID+" AND l.m_warehouse_id="+ ad_warehouseFrom_id+" AND s.AD_Client_ID="+AD_Client_ID+"" +
				" and s.m_locator_id = "+m_locatorfrom_id+"" +
				//" and cc.m_product_category_id = "+ M_Product_Category_ID +
				//+ "(  select m_product_category_id "+
				//"from m_product_category where m_product_category_parent_id in " +
				//"( select m_product_category_id from m_product_category  where  name like 'Ice cream FG BOX'  ) )"+		
				 " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID" +
				 " HAVING sum (s.QtyOnHand-s.QtyReserved) > 0" +
				 " order by p.Value" +
				 "");
		
				System.out.println("getProductListWithOutAttribute sql.toString()$$$$$$$$$$$$::"+sql.toString());
				log.fine("InvSQL=" + sql.toString());
					try
					{
						PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
						ResultSet rs = pstmt.executeQuery();
						while (rs.next())
						{
							Vector<Object> line = new Vector<Object>();
						    line.add(new Boolean(false));       //  line0-Selection===================0
							KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
							line.add(pp);                                                //===========line1[product key pair]
							line.add(rs.getBigDecimal(5));      //  3-Qty available    		//================line2[available qty]
							line.add(rs.getInt(6));
							data.add(line);
						}
					rs.close();
					pstmt.close();
				}
				catch (SQLException e)
				{
					log.log(Level.SEVERE, sql.toString(), e);
				}

		//System.out.println("data::"+data);
		return data;
	}

	/**
	 * 	Add ProductLine to form.
	 * 	Calls addProductLines if added product 
	 * 	@param Vector ProductLine
	 * 	
	 */
	private void addProductLine (Vector productLine)
	{
		int productId=0;
		//String availableQty="";
		KeyNamePair pp=(KeyNamePair)productLine.get(1);
		productId=pp.getKey();
		MProduct product = new MProduct(Env.getCtx(),productId,null);		
			
		BigDecimal availableQty=(BigDecimal)productLine.get(2);
		
		
		Integer row = (Integer)productLine.get(3);

		Integer production_ID = (Integer)productLine.get(5);
		BigDecimal productionQty=(BigDecimal)productLine.get(4);
		
		String attrDes ="";
		Integer attr_ID = (Integer)productLine.get(6);
		if(attr_ID > 0) {
			MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(), attr_ID, null);
			attrDes = attr.getDescription();
		}
			
		 if (product == null)
			return;
		 
		 BigDecimal qaCheckQty   =(BigDecimal)productLine.get(7);
		 BigDecimal moveQty =(BigDecimal)productLine.get(8);
		 
		addDisplay (product,availableQty,row, production_ID,productionQty,attrDes,qaCheckQty, moveQty);
	}	//	addProductLine

	/**
	 * 	Add Line to Display
	 * @param productionQty 
	 * @param production_ID 
	 *	@param parentM_Product_ID parent product
	 *	@param M_Product_ID product
	 *	@param bomType bom type
	 *	@param name name
	 *	@param lineQty qty
	 */

	private void addDisplay (MProduct product,BigDecimal availableQty,Integer row, Integer production_ID, 
			 BigDecimal productionQty, String attr, BigDecimal qaCheckQty , BigDecimal moveQty)
	{
		productRow =productRows.newRow();
		
		
		if(row%2==0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		//select 
		boolean selected = true;
		String title = "";
		
		String Srow=row.toString();
		Label labelrow= new Label (Srow);
		productRow.appendCellChild(labelrow,1);
		
		
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		productRow.appendCellChild(cb,1);

		//	Add to List & display
		int M_Product_ID=product.get_ID();
		String productName=product.getName();
		m_productList.add (new Integer(M_Product_ID));
		
		int C_Uom_ID = product.getC_UOM_ID();
		MUOM uom = new MUOM(Env.getCtx(),C_Uom_ID,null);
		
		//add product Name

		MProduction production = new MProduction(Env.getCtx(), production_ID,  null);
		Label t = new Label(production.getDocumentNo());
		productRow.appendCellChild(t,3);
				
		Label label = new Label(product.getValue());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label,2);

		Label label1 = new Label(product.getName());
		productRow.appendCellChild(label1,3);
		
		Label label3 = new Label(uom.getName());
		productRow.appendCellChild(label3,1);
		
		t = new Label(""+attr);
		productRow.appendCellChild(t,3);
		
		//Label label2 = new Label(product.getSKU());
		//productRow.appendCellChild(label2);
		
		t = new Label(""+productionQty);
		productRow.appendCellChild(t.rightAlign(),2);
		
		WNumberEditor movef = new WNumberEditor("movef", false, false, true, DisplayType.Quantity, "");
		movef.setReadWrite(false);
		movef.setValue(moveQty);
		//productRow.appendCellChild(movef.getComponent(),2);
		
		t = new Label(""+moveQty);
		productRow.appendCellChild(t.rightAlign(),2);

		availableQty.setScale(3,BigDecimal.ROUND_DOWN);				
		df.setMaximumFractionDigits(3);
		df.setMinimumFractionDigits(2);
		df.setGroupingUsed(false);
		String available_qty=df.format(availableQty);
		System.out.println(available_qty);
		Label labelAvailableQty= new Label (available_qty);
		productRow.appendCellChild(labelAvailableQty.rightAlign(),2);
		m_AvlQtyList.add(available_qty);
		
		
		/*added by priyanka,12-11-2019*/
		
		KeyNamePair[] FromwareHouseKeyNamePair = getWareHousesTo("0");
		Listbox moveWarehouseField = new Listbox();
		moveWarehouseField.setRows(1);
		moveWarehouseField.setMold("select");
		moveWarehouseField.removeAllItems();
		for (int i = 0; i < FromwareHouseKeyNamePair.length; i++)
		{
			moveWarehouseField.appendItem(FromwareHouseKeyNamePair[i].getName(), FromwareHouseKeyNamePair[i]);
			
		}
		moveWarehouseField.setWidth("220px");
		//productRow.appendCellChild(moveWarehouseField,3);
		moveWarehouseField.addEventListener(Events.ON_SELECT, this);
		warehouseToList.add(moveWarehouseField);
		
		
		
		KeyNamePair[] locatorToKeyNamePair = getToLocators("0");
		Listbox locatorToField = new Listbox();
		locatorToField.setRows(1);
		locatorToField.setMold("select");
		locatorToField.removeAllItems();
		
		for (int i = 0; i < locatorToKeyNamePair.length; i++)
		{
			locatorToField.appendItem(locatorToKeyNamePair[i].getName(), locatorToKeyNamePair[i]);
		}


		//productRow.appendCellChild(locatorToField,2);
		//locatorToLabel.setStyle("font-weight:bold;");
		locatorToField.addEventListener(Events.ON_SELECT, this);
		locatorToList.add(locatorToField);
		
		/*end*/
		
		
		Textbox salesEnterQty = new Textbox();
		salesEnterQty.setValue("0");
		salesEnterQty.setWidth("70px");
		salesEnterQty.setEnabled(false); 
		salesEnterQty.addEventListener(Events.ON_OK, this);
		salesEnterQty.addEventListener(Events.ON_CHANGE, this);
		//productRow.appendChild(salesEnterQty);
		enterQtyList.add(salesEnterQty);
		
		/*
		Textbox salesStripQty = new Textbox();
		salesStripQty.setValue("0");
		salesStripQty.setWidth("70px");
		salesStripQty.setEnabled(false); 
		productRow.appendChild(salesStripQty);
		salesStripQty.addEventListener(Events.ON_OK, this);
		salesStripQty.addEventListener(Events.ON_CHANGE, this);
		stripQtyList.add(salesStripQty);
		*/
		
		WNumberEditor qacheckQtyf = new WNumberEditor("qacheckQtyf", false, false, true, DisplayType.Quantity, "");
		qacheckQtyf.setReadWrite(false);
		qacheckQtyf.setValue(qaCheckQty);
		productRow.appendCellChild(qacheckQtyf.getComponent(),2);
		
		WNumberEditor movQty = new WNumberEditor("productAmt", false, false, true, DisplayType.Quantity, "");
		movQty.setReadWrite(false);
		productRow.appendCellChild(movQty.getComponent(),2);
		numberBox.add(movQty);
			
		if(availableQty.signum()!=1)
		{
			cb.setEnabled(false);
			movQty.setReadWrite(false);
		}

	}	//	addDisplay

	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		Object orgFieldValue = orgField.getValue();
		
		//	Toggle Qty Enabled
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//	need to de-select the others in group	
			if (source instanceof Radio)
			{
				//	find Button Group
				Iterator it = m_buttonGroups.values().iterator();
				
				while (it.hasNext())
				{
					Radiogroup group = (Radiogroup)it.next();
					Enumeration en = (Enumeration) group.getChildren();
				
					while (en.hasMoreElements())
					{
						//	We found the group
						if (source == en.nextElement())
						{
							Enumeration info = (Enumeration) group.getChildren();
							
							while (info.hasMoreElements())
							{
								Object infoObj = info.nextElement();
								if (source != infoObj)
									cmd_selection(infoObj);
							}
						}
					}
				}
			}
			
			////////////////////////////////my enable okk
			enableOK();
			
		}	//	JCheckBox or JRadioButton
		else if (source == wareHouseField)
		{
			
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			locatorField.removeAllItems();
			dispose();
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				ad_warehouseFrom_id=Integer.valueOf( wareHouseFieldvalue+"").intValue();
				
				if(ad_warehouseFrom_id >0)
				{
					KeyNamePair[] keyNamePair = getLocators(""+ad_warehouseFrom_id);
					locatorField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
			}
			
			
			/*
			 * MFGNoField.removeAllItems(); KeyNamePair[] keyNamePair =
			 * getMFGOrders(M_ProductionBatch_ID); for (int i = 0; i < keyNamePair.length;
			 * i++) { MFGNoField.appendItem(keyNamePair[i].getName(), keyNamePair[i]); }
			 */
			
		}
		else if(source == MFGNoField) {
			M_ProductionBatch_ID=0;
			dispose();
			ListItem listitem = MFGNoField.getSelectedItem();
			KeyNamePair accountFieldKeyNamePair = null;
			Object accountFieldvalue = null;
			if (listitem != null) {
				accountFieldKeyNamePair = (KeyNamePair) listitem.getValue();
				accountFieldvalue = accountFieldKeyNamePair.getKey();
				M_ProductionBatch_ID = Integer.valueOf(accountFieldvalue + "").intValue();				
			}
			
			M_Production_ID =0;
			Env.setContext(Env.getCtx(), form.getWindowNo(), "M_ProductionBatch_ID", M_ProductionBatch_ID);
			Env.setContext(Env.getCtx(), form.getWindowNo(), "Warehouse_ID", ad_warehouseFrom_id);
			Env.setContext(Env.getCtx(), form.getWindowNo(), "Locator_ID", m_locatorfrom_id);
			
			updateproductionSearchField();
			
			/*
			 * KeyNamePair[] productCategoryPair = getProduction(M_ProductionBatch_ID);
			 * ProductionField.removeAllItems(); for (int i = 0; i <
			 * productCategoryPair.length; i++) {
			 * ProductionField.appendItem(productCategoryPair[i].getName(),
			 * productCategoryPair[i]); }
			 */	
		}
		else if (source == wareHousetoField)
		{
			m_warehouseTo_ID=0;
			ListItem listitemWareHouse = wareHousetoField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			locatortoField.removeAllItems();
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				m_warehouseTo_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
				
			}
			m_LocatorTo_ID=0;
			KeyNamePair[] keyNamePair = getLocators(""+m_warehouseTo_ID);
			locatortoField.removeAllItems();
			for (int i = 0; i < keyNamePair.length; i++)
			{
				locatortoField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
			}
		}
		else if(source == locatortoField)
		{
			ListItem listitemLocator = locatortoField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			Object locatorFieldvalue=null;
			m_LocatorTo_ID=0;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				m_LocatorTo_ID=Integer.valueOf( locatorFieldvalue+"").intValue();
				
				
			}
			
		}
		/*
		else if(source == ProductionField)
		{
			ListItem listitemLocator = ProductionField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			Object locatorFieldvalue=null;
			M_Production_ID=0;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				M_Production_ID=Integer.valueOf( locatorFieldvalue+"").intValue();								
			}
			
			if(M_Production_ID > 0) {
				
				MProduction production = new MProduction(Env.getCtx(), M_Production_ID, null);
				MProduct prod = new MProduct(Env.getCtx(),production.getM_Product_ID(),null);
			
				Vector<Object> line = new Vector<Object>();
			    line.add(new Boolean(false));       //  line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(prod.get_ID(), prod.getName());//--product id,name
				line.add(pp);                                                //===========line1[product key pair]
				line.add(Env.ZERO);      //  3-Qty available    		//================line2[available qty]
				line.add(1);
				 
				productList.add(line);
			}
			
			
			createMainPanel();
			enableOK();
		}
		*/
		
		/*blocked by priyanka*/
		/*
		else if(source == moveWarehouseField)
		{
			ListItem listitemWareHouse = moveWarehouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			locatorToField.removeAllItems();
			//dispose();
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				ad_warehouseTo_id=Integer.valueOf( wareHouseFieldvalue+"").intValue();
				
				if(ad_warehouseTo_id >0)
				{
					KeyNamePair[] keyNamePair = getToLocators(""+ad_warehouseTo_id);
					locatorToField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						locatorToField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
			}
			
		}
		*/
		else if(source == locatorField)
		{
			ListItem listitemLocator = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			Object locatorFieldvalue=null;
			//locatorField.removeAllItems();
			dispose();
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				m_locatorfrom_id=Integer.valueOf( locatorFieldvalue+"").intValue();
				
				
			}
			
			
			
			if(M_Product_Category_ID>0 && ad_warehouseFrom_id > 0 && m_locatorfrom_id>0)
			{
				createMainPanel();
				enableOK();
			}
			
			
		}
		/*Blocked by priyanka*/
		
		/*
		else if (source == locatorToField)
		{
			ListItem listitemToLocator = locatorToField.getSelectedItem();
			KeyNamePair locatorToFieldKeyNamePair = null;
			Object locatorToFieldvalue=null;
			//locatorField.removeAllItems();
			//dispose();
			if (listitemToLocator != null)
			{
				locatorToFieldKeyNamePair = (KeyNamePair)listitemToLocator.getValue();
				locatorToFieldvalue= locatorToFieldKeyNamePair.getKey();
				M_LocatorTo_ID=Integer.valueOf( locatorToFieldvalue+"").intValue();
				
				
			}
			*/
			/*
			if(M_Product_Category_ID>0 && ad_warehouseFrom_id > 0 && m_locatorfrom_id>0)
			{
				createMainPanel();
				enableOK();
			}*/
		/*	
		}
		*/
		else if (source == ProCategoryField)
		{
			
			if(AD_OrgTo_ID<=0) {
				FDialog.error(m_WindowNo, form, "Error", "Select Org To");
				return;
			}
			
			ListItem listitemCategory = ProCategoryField.getSelectedItem();
			KeyNamePair categoryFieldKeyNamePair = null;
			Object categoryFieldvalue=null;
			dispose();
			if (listitemCategory != null)
			{
				categoryFieldKeyNamePair = (KeyNamePair)listitemCategory.getValue();
				categoryFieldvalue= categoryFieldKeyNamePair.getKey();
				M_Product_Category_ID=Integer.valueOf( categoryFieldvalue+"").intValue();
				String categoryName=categoryFieldKeyNamePair.getName();

				if(categoryName.compareTo("Finished Goods")==0){
					cbVat.setSelected(true);
				}
				
			}
			if(M_Product_Category_ID>0)
			{
				createMainPanel();
				enableOK();
			}
			
			
		}
		else if (source == typeField)
		{
			m_type_ID=0;
			
			ListItem listitemType = typeField.getSelectedItem();
			KeyNamePair typeFieldKeyNamePair = null;
			Object typeFieldvalue=null;
			//dispose();
			if (listitemType != null)
			{
				typeFieldKeyNamePair = (KeyNamePair)listitemType.getValue();
				typeFieldvalue= typeFieldKeyNamePair.getKey();
				m_type_ID=Integer.valueOf( typeFieldvalue+"").intValue();
			}
		}
		else if(source instanceof Listbox) /*added by priyanka*/
		{
			for(int i = 0; i < warehouseToList.size(); i++)
			{
				if (source == warehouseToList.get(i) )
				{
					int warehouseTo_ID = 0;
					
					Listbox typeField1 =  (Listbox)(warehouseToList.get(i));
					
					ListItem listitemType_1 = typeField1.getSelectedItem();
					KeyNamePair typeFieldKeyNamePair = null;
					Object typeFieldvalue=null;
					
					if (listitemType_1 != null)
					{
						typeFieldKeyNamePair = (KeyNamePair)listitemType_1.getValue();
						typeFieldvalue= typeFieldKeyNamePair.getKey();
						warehouseTo_ID = Integer.valueOf( typeFieldvalue+"").intValue();
					}
					
					
					KeyNamePair[] locatorToKeyNamePair = getToLocators("" +warehouseTo_ID);
					Listbox locatorToField = (Listbox) locatorToList.get(i);;
					locatorToField.setRows(1);
					locatorToField.setMold("select");

					locatorToField.removeAllItems();
					for (int j = 0; j < locatorToKeyNamePair.length; j++)
					{
						locatorToField.appendItem(locatorToKeyNamePair[j].getName(), locatorToKeyNamePair[j]);
						
					}
					
					
				}
			}
			
		}

		else if (source instanceof Textbox)
		{
			for (int i = 0; i < enterQtyList.size(); i++)
			{
				if (source == enterQtyList.get(i))
				{
					int M_Product_ID = ((Integer)m_productList.get(i)).intValue();

					MProduct prod = new MProduct(Env.getCtx(),M_Product_ID,null);
					
					String s_enterQty=((Textbox)enterQtyList.get(i)).getValue();
					String s_stripQty=((Textbox)stripQtyList.get(i)).getValue();
					
					BigDecimal enterQty=Env.ZERO;
					BigDecimal stripQty=Env.ZERO;

					try{
						enterQty=new BigDecimal(s_enterQty);
						if(enterQty.compareTo(Env.ZERO)<=0){
							FDialog.error(m_WindowNo, form, "Error", "Entered Qty must be greater than zero for prod : "+prod.getValue()+"-"+prod.getName());
							return;
						}
						
					}catch (Exception e1) {
						FDialog.error(m_WindowNo, form, "Error", "Please enter correct qty for prod : "+prod.getValue()+"-"+prod.getName());
						return;
					}
					
					/*
					if(s_stripQty != null && !s_stripQty.equals("")){
						stripQty=new BigDecimal(s_stripQty);
						if(stripQty.compareTo(Env.ZERO)>0){
							//FDialog.error(m_WindowNo, form, "Error", "Strip Qty must be greater than zero for prod : "+prod.getValue()+"-"+prod.getName());
							//return;
							
							if(prod.getstrip_qty() != null && prod.getstrip_qty().compareTo(Env.ZERO) > 0)
								stripQty=stripQty.multiply(Env.ONE.divide(prod.getstrip_qty(),2,BigDecimal.ROUND_HALF_UP));
							else{
								FDialog.error(m_WindowNo, form, "Error", "Product Strip Qty Not Found prod : "+prod.getValue()+"-"+prod.getName());
								return;
							}
						}
						
					}
					*/
					
					BigDecimal shipQty=enterQty.add(stripQty);
					
					WNumberEditor shipQtyBox=(WNumberEditor)numberBox.get(i);
					shipQtyBox.setValue(shipQty);

				}
				
				if (source == stripQtyList.get(i))
				{
					int M_Product_ID = ((Integer)m_productList.get(i)).intValue();
					MProduct prod = new MProduct(Env.getCtx(),M_Product_ID,null);
					
					String s_enterQty=((Textbox)enterQtyList.get(i)).getValue();
					String s_stripQty=((Textbox)stripQtyList.get(i)).getValue();
					
					BigDecimal enterQty=Env.ZERO;
					BigDecimal stripQty=Env.ZERO;
					/*
					try{
						stripQty=new BigDecimal(s_stripQty);
						if(stripQty.compareTo(Env.ZERO)<=0){
							FDialog.error(m_WindowNo, form, "Error", "Strip Qty must be greater than zero for prod : "+prod.getValue()+"-"+prod.getName());
							return;
						}
						if(prod.getstrip_qty() != null && prod.getstrip_qty().compareTo(Env.ZERO) > 0)
							stripQty=stripQty.multiply(Env.ONE.divide(prod.getstrip_qty(),2,BigDecimal.ROUND_HALF_UP));
						else{
							FDialog.error(m_WindowNo, form, "Error", "Product Strip Qty Not Found for prod : "+prod.getValue()+"-"+prod.getName());
							return;
						}
						
					}catch (Exception e1) {
						FDialog.error(m_WindowNo, form, "Error", "Please enter correct qty for prod : "+prod.getValue()+"-"+prod.getName());
						return;
					}
					*/
					if(s_enterQty != null && !s_enterQty.equals("")){
						enterQty=new BigDecimal(s_enterQty);
					}
					
					
					BigDecimal shipQty=enterQty.add(stripQty);
					
					WNumberEditor shipQtyBox=(WNumberEditor)numberBox.get(i);
					shipQtyBox.setValue(shipQty);
				}
			}
			
		}	
		
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			if(productList.size()!=0)
				move_isCheck();	
			else{
				FDialog.error(m_WindowNo, form, "Error", "No record has been found.");
			}
		}
		

		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		else
		{
			System.out.println("AnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSE");
			
			if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
			{
				createMainPanel();
				enableOK();
			}
		}
	}	//	actionPerformed

	private void updateproductionSearchField() throws Exception {
		ProductionField.refreshLookup();
	}

	private KeyNamePair[] getProduction(int m_ProductionBatch_ID) {
		
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		int loginWarHouse = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sql = null;
		
		sql = ""
				+ " \n"
				+ " select mp.m_production_id ,mp.documentno \n"
				+ " from m_production mp \n"
				+ " where m_productionbatch_id > 0 and isactive ='Y'\n"
				+ "  and m_productionbatch_id = "+m_ProductionBatch_ID;
		System.out.println("getMFGOrders::sql" + sql);
		return DB.getKeyNamePairs(sql, true);
	
	}

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void move_isCheck()
	{
		try 
		{
			
			String isPeriodOpen=isPeriodOpen();
			if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
			{
				isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered=false;// 29 July 09
				return ;
			}
			
			getLocatorTo(AD_Org_ID);
			if(locatorTo_ID <=0)
			{
				//FDialog.error(m_WindowNo, form, "FillMandatory", "There is no transit location for this organization");
				//return;	
			}

			//if(m_type_ID <= 0){
			//	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Movement Type.");
			//	return;	
			//}
			
			

			BigDecimal TotalQty=Env.ZERO;
			BigDecimal TotalMovementQty=Env.ZERO;
			String productName="";
			MProduct product1=null; 
			String givenMovementList_msg="<b><font size=1>Confirm Movement Qty.</font></b>";
			givenMovementList_msg=givenMovementList_msg+"<br>" +
					"<table border='1'>" +
						"<tr>" +
						    "<td BGCOLOR='#C0C0C0'><font size=1>Product Name</font></td>"+
							"<td BGCOLOR='#33ccff'><font size=1>Available Quantity</font></td>" +
							"<td BGCOLOR='#33FFCC'><font size=1>Movement Quantity</font></td>" +
						"</tr>";
			
			
			
			//  Locator To
			
			/*int M_WareHouseTo_ID =0;
			if(ad_warehouseTo_id <= 0)//less than or equl
			{
				
				//FDialog.error(m_WindowNo, form, "FillMandatory", "select Warehouse for movement");
				//return;
			}
			else
			{
				M_WareHouseTo_ID = ad_warehouseTo_id;
				
			}
			*/
			
			if(m_warehouseTo_ID <= 0)
			{
				FDialog.info(m_WindowNo, form,"Please select warehouse to.");
				isEntered=false;
				return;
			}
			
			if(m_LocatorTo_ID <= 0)
			{
				FDialog.info(m_WindowNo, form,"Please select locator to.");
				isEntered=false;
				return;
			}
									
			
			for (int i=0; i<m_selectionList.size() ; i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))						
				{	
					Vector prLine=(Vector)productList.get(i);
					BigDecimal availableQty=(BigDecimal)prLine.get(2);
					WNumberEditor mov_Qty = (WNumberEditor)numberBox.get(i);
					BigDecimal movemntqty=(BigDecimal)mov_Qty.getValue();
					
					int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
					product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
					productName=product1.getName();
				
					if(movemntqty == null)
					{
						FDialog.error(m_WindowNo, form, "Error", "Please give the movement quantity ["+productName+"]");
						isEntered=false;// 29 July 09
						return;
					}
				
					if(availableQty.compareTo(movemntqty)<0)
					{					
						FDialog.info(m_WindowNo, form,"The product quantity is not available.["+productName+"]");
						isEntered=false;
						return;
					}
					
					
					/*added by priyanka**/
					/*
					int warehouseTo_ID = 0;
					int locatorTo_ID = 0;
					
					Listbox typeField1 =  (Listbox)(warehouseToList.get(i));
					
					ListItem listitemType_1 = typeField1.getSelectedItem();
					KeyNamePair typeFieldKeyNamePair = null;
					Object typeFieldvalue=null;
					
					if (listitemType_1 != null)
					{
						typeFieldKeyNamePair = (KeyNamePair)listitemType_1.getValue();
						typeFieldvalue= typeFieldKeyNamePair.getKey();
						warehouseTo_ID = Integer.valueOf( typeFieldvalue+"").intValue();
					}
					if(warehouseTo_ID <= 0)
					{
						FDialog.info(m_WindowNo, form,"Please select warehouse to.");
						isEntered=false;
						return;
					}
					
					Listbox typeField2 =  (Listbox)(locatorToList.get(i));
					
					ListItem listitemType_2 = typeField2.getSelectedItem();
					KeyNamePair typeFieldKeyNamePair_1 = null;
					Object typeFieldvalue_1=null;
					
					if (listitemType_2 != null)
					{
						typeFieldKeyNamePair_1 = (KeyNamePair)listitemType_2.getValue();
						typeFieldvalue_1= typeFieldKeyNamePair_1.getKey();
						locatorTo_ID = Integer.valueOf( typeFieldvalue_1+"").intValue();
					}
					
					if(locatorTo_ID <= 0)
					{
						FDialog.info(m_WindowNo, form,"Please select locator to.");
						isEntered=false;
						return;
					}
					
					/*end*/
				}
			
			}
			
			HashMap moveMap=new HashMap(); //12 Oct 09				
			//validations
			boolean isAtLeastOneSelected=false;
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					isAtLeastOneSelected=true;
					int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
					product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
					productName=product1.getName();
					
					WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
					BigDecimal movementQty = (BigDecimal)movQty.getValue();
					
					if(movementQty == null)
					{
						FDialog.error(m_WindowNo, form, "Error", "Please give the movement quantity ["+productName+"]");
						isEntered=false;// 29 July 09
						return;
					}
					
					TotalMovementQty=TotalMovementQty.add(movementQty);
					
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);

					TotalQty=Env.ZERO;
					TotalQty=TotalQty.add(movementQty);
					


					if(movementQty.compareTo(m_AvlQty)==1)
					{
						FDialog.error(m_WindowNo, form, "Error", "Movement qty must be less than/equal avlQty .["+product1.getName()+"-"+product1.getValue()+""+"]");
						isEntered=false;// 29 July 09
						return;
					}
					if(movementQty.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, form, "Error", "Movement qty can not be less than/equal Zero .["+product1.getName()+"-"+product1.getValue()+""+"]");
						isEntered=false;// 29 July 09
						return;
					}
					
					


					givenMovementList_msg=givenMovementList_msg+"" +
							"<tr>" +
								"<td><font size=-2>"+productName+"["+product1.getValue()+"]"+"</font></td>" +
								"<td><font size=-2>"+m_AvlQty+"</font></td>" +
								"<td><font size=-2>"+movementQty+"</font></td>" +
							    "</tr>";
								
								//12 Oct 09
								Vector v=new Vector();
								BigDecimal sumQty=Env.ZERO;
								BigDecimal qty2=movementQty;
								if(moveMap.containsKey(""+M_Product_ID1))
								{
									v=(Vector)moveMap.get(""+M_Product_ID1);
									BigDecimal qty1=Env.ZERO;
									qty1=(BigDecimal)v.get(1);
									sumQty=qty1.add(qty2);
									v.set(1,sumQty);
								}
								else
								{
									sumQty=qty2;
									v.add(0, product1.getValue());
									v.add(1,sumQty);
									moveMap.put(""+M_Product_ID1, v);
								}
				}
			}		
			//if no row selected		
			if(!isAtLeastOneSelected)
			{
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				isEntered=false;// 29 July 09
				return;
			}

			//12 Oct 09
			BigDecimal qty3=Env.ZERO;
			givenMovementList_msg=givenMovementList_msg+"<tr><td colspan=4>";
			Set entries = moveMap.entrySet();
		    Iterator it = entries.iterator();
		    while (it.hasNext()) 
		    {
		      Map.Entry entry = (Map.Entry) it.next();
		      Vector v1=new Vector();
		      v1=(Vector)entry.getValue();
		      String prodVal=(String)v1.get(0);
		      BigDecimal qty1=(BigDecimal)v1.get(1);
		      String str=prodVal+":"+qty1;
		      
				qty1.setScale(2,BigDecimal.ROUND_DOWN);				
				df.setMaximumFractionDigits(3);
				df.setMinimumFractionDigits(1);
				df.setGroupingUsed(false);
		      
		      givenMovementList_msg=givenMovementList_msg+"" +
		      		"<tr >" +
		      		"<td BGCOLOR='#87AFC7'><font size=-2>"+prodVal+"</font></td>" +
		      		"<td BGCOLOR='#FFFF00'><font size=-2>"+qty1+"</font></td>" +
					"</tr>" 
				;
		      qty3=qty3.add(qty1);
		    }
		    

			
		    givenMovementList_msg=givenMovementList_msg+"</td></tr>" ;
			 givenMovementList_msg=givenMovementList_msg+"" +
		 		"<tr>" +
		 			"<td ><font size=-2>GrandTotal:</font></td>" +
		 			"<td colspan=3><font size=-1><center>Product:<b>"+qty3+"</center></b></font></td>" +
		 		"</tr>" +
		 		"";

			givenMovementList_msg=givenMovementList_msg+"</table>";
			givenMovementList_msg=givenMovementList_msg+"<table>";
			/*boolean ask=FDialog.ask(m_WindowNo, form, givenMovementList_msg);
			if(ask)
			{	
				// 12 July 09
				if(!isSave)
				{	
					cmd_save();
				}
				else
				{
					info="Record Already Saved.";
					FDialog.info(m_WindowNo, form, info);
				}
				isEntered=false;// 29 July 09
			}
			else
			{
				isEntered=false;// 29 July 09
				return;
			}*/
			
			C_DocType_ID = getDocType("FG Movement");
			
			if( C_DocType_ID <=0) {
				
				FDialog.error(m_WindowNo, form, "Error", " 'FG Movement'  Document type not found");
				isEntered=false;// 29 July 09
				return;
			}
			
			
			
			
			try {
				FDialog.ask(m_WindowNo, form,"",givenMovementList_msg, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								if(!isSave)
								{	
									print_rec_ID=0;
									cmd_save();
								}
								else
								{
									info="Record Already Saved.";
									FDialog.info(m_WindowNo, form, info);
								}
								isEntered=false;// 29 July 09
								
								
								//
								try
								{
									SessionManager.getAppDesktop().closeActiveWindow();
								}
								catch (Exception e3) 
								{
									System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
								}	
								if(isSave)
								{	
									if(info !=null && !info.equals(""))
									{
										//01 Sep 09				
										//FDialog.info(m_WindowNo, form, info);
										//=======report print 
										int doc_ID= print_rec_ID;
										   try {
												FDialog.ask(m_WindowNo, form,info+"\n Make sure your printer is ready. <br>", new Callback<Boolean>() {
													
													@Override
													public void onCallback(Boolean result) 
													{
															if(result)
															{
																printReport(doc_ID, "FG Transfer Note");
															}
																											
													}

													
												});
											} catch (Exception e2) {
											}

									}
								}
								else{
									if(info !=null && !info.equals(""))
									{
										FDialog.error(m_WindowNo, form, "Rollbacked:",info);info="";												
									}
								}
							}
							else{
								isEntered=false;// 29 July 09
								return;
							}
					}
				});
			} 
			catch (Exception e) {
				isEntered=false;
			}
			
		} catch (Exception e1) 
		{
			e1.printStackTrace();
		}
		
	}
	
	
	private void enableOK()
	{
		//	Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();

		   if ((orgFieldValue != null && orgFieldValue.toString().length() > 0))
		   {
			   OK=true;
		   }
		   else
		   {
			   OK=false;
		   }
		confirmPanel.setEnabled("Ok", OK);
	}
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	private void cmd_selection (Object source)
	{   
		//allSelectField added by Shanzida 2024-03-03
		if(source == allSelectField) 
			{
			for (int i = 0; i < m_selectionList.size(); i++)
				{
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
	                if (m_AvlQty.signum()!=1)
	                {
	                	Checkbox cb = (Checkbox)m_selectionList.get(i);
	                	WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
	    				movQty.setValue(Env.ZERO);
	                	cb.setEnabled(false);
	                	
	                }
	                else
	                {
	                	if(allSelectField.isChecked())
	                	{   

		                	boolean selected = true;
		    				Checkbox cb = (Checkbox)m_selectionList.get(i);
		    				cb.setSelected(allSelectField.isChecked());
		    				WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
		    				movQty.setValue(m_AvlQty);
		    				movQty.setReadWrite(selected);
		    				movQty.getComponent().getDecimalbox().setFocus(true);
		    				
		    				Textbox s_enterQty=(Textbox)enterQtyList.get(i);
		    				s_enterQty.setEnabled(selected);
	                		
	                	}
	                	else
	                	{
		                	boolean selected = false;
		    				Checkbox cb = (Checkbox)m_selectionList.get(i);
		    				cb.setSelected(selected);
		    				WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
		    				movQty.setReadWrite(selected);
		    				
		    				Textbox s_enterQty=(Textbox)enterQtyList.get(i);
		    				s_enterQty.setEnabled(selected);
	                	}
	                	
	                }
					
				}
			}
		//allSelectField added by Shanzida 2024-03-03
		else {
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (source == m_selectionList.get(i))
				{
					boolean selected = isSelectionSelected(source);
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
	
					WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
					movQty.setValue(m_AvlQty);
					movQty.setReadWrite(selected);
					movQty.getComponent().getDecimalbox().setFocus(true);
					
					Textbox s_enterQty=(Textbox)enterQtyList.get(i);
					s_enterQty.setEnabled(selected);
	
					//Textbox s_stripQty=(Textbox)stripQtyList.get(i);
					//s_stripQty.setEnabled(selected);
					return;
				}
			}
		}
		log.log(Level.SEVERE, "not found - " + source);
	}	//	cmd_selection

	/**
	 * 	Is Selection Selected
	 *	@param source CheckBox or RadioButton
	 *	@return true if selected
	 */
	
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

	/**************************************************************************
	 * 	Save Selection
	 * 	@return true if saved
	 * @throws Exception 
	 */
	
	//private boolean isSave=false;
	private void cmd_save()
	{
		save_Move();
		//return isSave;
	}	//	cmd_save
	
	
	private void save_Move()
	{
		
			//get current timestamp
			Timestamp now = new Timestamp(System.currentTimeMillis()); 
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			//  Organization
			Object orgFieldvalue  = null;
			orgFieldvalue = orgField.getValue();
			//int AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();


			//  Locator To
			int M_WareHouseTo_ID =0;
			Object moveWarehouseFieldvalue =null;
			//ListItem moveWarehouseFieldvalueListitem = moveWarehouseField.getSelectedItem();
			KeyNamePair moveOrgKeyNamePair = null;
			/*if (moveWarehouseFieldvalueListitem != null)
			{
				moveOrgKeyNamePair = (KeyNamePair)moveWarehouseFieldvalueListitem.getValue();
				moveWarehouseFieldvalue= moveOrgKeyNamePair.getKey();
			}*/
			if(moveWarehouseFieldvalue!=null)
			{
				M_WareHouseTo_ID = Integer.valueOf(moveWarehouseFieldvalue+"").intValue();
			}

			
			/*if(ad_warehouseTo_id <= 0)//less than or equl
			{
				//FDialog.error(m_WindowNo, form, "FillMandatory", "select warehouse for movement");
				//return;
			}
			else
			{
				M_WareHouseTo_ID = ad_warehouseTo_id;
				
			}
			*/
			
			if(m_warehouseTo_ID <= 0)
			{
				FDialog.info(m_WindowNo, form,"Please select warehouse to.");
				return;
			}
			
			if(m_LocatorTo_ID <= 0)
			{
				FDialog.info(m_WindowNo, form,"Please select locator to.");
				return;
			}
			
			getLocatorTo(AD_Org_ID);
			if(locatorTo_ID <=0)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "There is no transit location for this organization");
				return;
				
			}

			//if(m_type_ID <= 0){
			//	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Movement Type.");
			//	return;	
			//}
			
			String moveType="";
			
			if(m_type_ID == 1){
				moveType="Normal";
			}
			if(m_type_ID == 2){
				moveType="Recover";
			}
			if(m_type_ID == 3){
				moveType="Replace";
			}
			
			moveType="FG Movement";
			
			Object wareHouseFieldvalue =null;
			ListItem wareHouse_listitem = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			int M_Warehouse_ID=0;
			if (wareHouse_listitem != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)wareHouse_listitem.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
			}
			if(wareHouseFieldvalue!=null)
			{
				M_Warehouse_ID = Integer.valueOf(wareHouseFieldvalue+"").intValue();
			}
			
					
			for (int i=0; i<m_selectionList.size() ; i++)
			{
			if (isSelectionSelected(m_selectionList.get(i)))						
			{	
				Vector prLine=(Vector)productList.get(i);
				BigDecimal availableQty=(BigDecimal)prLine.get(2);
				WNumberEditor mov_Qty = (WNumberEditor)numberBox.get(i);
				BigDecimal movementqty=(BigDecimal)mov_Qty.getValue();
				if(availableQty.compareTo(movementqty)<0)
				{					
					FDialog.info(m_WindowNo, form,"The product quantity is not available.");
					isEntered=false;
					return;
				}
				
			}
			
			}
	
			MMovement mMovement =null;
			MMovement umMovement =null;
			boolean isMovementCreated=false;
			boolean isSecondMovementCreated=false;
			BigDecimal TotalQty=Env.ZERO;
			BigDecimal TotalMovementQty=Env.ZERO;
			String productName="";
			MProduct product1=null;
			M_Movement_ID=0; // 01Sep 09
			//validations
			boolean isAtLeastOneSelected=false;
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					isAtLeastOneSelected=true;
					 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
					 product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
					 productName=product1.getName();
					 
				
					WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
					BigDecimal movementQty=(BigDecimal)movQty.getValue();
					TotalMovementQty=TotalMovementQty.add(movementQty);
					
	
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
	
					TotalQty=Env.ZERO;
				
					if(TotalQty.compareTo(m_AvlQty)==1)
					{
						FDialog.error(m_WindowNo, form, "Error", "(movement qty) must be less than avlQty .["+product1.getName()+"-"+product1.getValue()+""+"]");
						return;
					}
					
					/*added by priyanka**/
					/*
					int warehouseTo_ID = 0;
					int locatorTo_ID = 0;
					
					Listbox typeField1 =  (Listbox)(warehouseToList.get(i));
					
					ListItem listitemType_1 = typeField1.getSelectedItem();
					KeyNamePair typeFieldKeyNamePair = null;
					Object typeFieldvalue=null;
					
					if (listitemType_1 != null)
					{
						typeFieldKeyNamePair = (KeyNamePair)listitemType_1.getValue();
						typeFieldvalue= typeFieldKeyNamePair.getKey();
						warehouseTo_ID = Integer.valueOf( typeFieldvalue+"").intValue();
					}
					if(warehouseTo_ID <= 0)
					{
						FDialog.info(m_WindowNo, form,"Please select warehouse to.");
						isEntered=false;
						return;
					}
					
					Listbox typeField2 =  (Listbox)(locatorToList.get(i));
					
					ListItem listitemType_2 = typeField2.getSelectedItem();
					KeyNamePair typeFieldKeyNamePair_1 = null;
					Object typeFieldvalue_1=null;
					
					if (listitemType_2 != null)
					{
						typeFieldKeyNamePair_1 = (KeyNamePair)listitemType_2.getValue();
						typeFieldvalue_1= typeFieldKeyNamePair_1.getKey();
						locatorTo_ID = Integer.valueOf( typeFieldvalue_1+"").intValue();
					}
					
					if(locatorTo_ID <= 0)
					{
						FDialog.info(m_WindowNo, form,"Please select locator to.");
						isEntered=false;
						return;
					}
					
					/*end*/

					
				}
			}		
			//if no row selected		
			if(!isAtLeastOneSelected)
			{
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				return;
			}
			//start saving
			try
			{
				trx = Trx.get(Trx.createTrxName(trxName), true);
				System.out.println("WIcecreamMovement.java=====trx.getTrxName()::"+trx.getTrxName());
				System.out.println("IsTransaction Active: "+trx.isActive());
		      	trx.start();
				System.out.println("IsTransaction Active: "+trx.isActive());
				
				if(trx.isActive())
			    {	
					set_TrxName(trx.getTrxName());
			
					boolean is_save = true;
					for (int i = 0; i < m_selectionList.size(); i++)
					{
						if (isSelectionSelected(m_selectionList.get(i)))
						{
							//insert product componenets
							WNumberEditor movQty1 = (WNumberEditor)numberBox.get(i);
							BigDecimal MovementQty=(BigDecimal)movQty1.getValue();
							int M_Product_ID = ((Integer)m_productList.get(i)).intValue();
							int M_AttributeSetInstance_ID=0;
							String DocumentNo = null;
							
							
							/*added by priyanka**/
							/*
							int warehouseTo_ID = 0;
							int locatorTo_ID_1 = 0;
							
							Listbox typeField1 =  (Listbox)(warehouseToList.get(i));
							
							ListItem listitemType_1 = typeField1.getSelectedItem();
							KeyNamePair typeFieldKeyNamePair = null;
							Object typeFieldvalue=null;
							
							if (listitemType_1 != null)
							{
								typeFieldKeyNamePair = (KeyNamePair)listitemType_1.getValue();
								typeFieldvalue= typeFieldKeyNamePair.getKey();
								warehouseTo_ID = Integer.valueOf( typeFieldvalue+"").intValue();
							}
							
							
							Listbox typeField2 =  (Listbox)(locatorToList.get(i));
							
							ListItem listitemType_2 = typeField2.getSelectedItem();
							KeyNamePair typeFieldKeyNamePair_1 = null;
							Object typeFieldvalue_1=null;
							
							if (listitemType_2 != null)
							{
								typeFieldKeyNamePair_1 = (KeyNamePair)listitemType_2.getValue();
								typeFieldvalue_1= typeFieldKeyNamePair_1.getKey();
								locatorTo_ID_1 = Integer.valueOf( typeFieldvalue_1+"").intValue();
							}
							
							/*end*/

							String m_AvlQty_str= (String)m_AvlQtyList.get(i);
							BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
					
							String descriptn="";
							descriptn= (String)description.getValue();
							//int C_DocType_ID=0;
							if(TotalMovementQty.compareTo(Env.ZERO)==1 && !isMovementCreated)
							{	
								mMovement = new MMovement (Env.getCtx(), 0, get_TrxName());
								//description="Icecream Product Movement-"+now;
								if(moveType !=null && moveType.isEmpty()) {
									mMovement.setDescription(descriptn);
								}else if(moveType !=null && !moveType.isEmpty()) {
									mMovement.setDescription(descriptn+"||Type="+moveType);
								}
								//C_DocType_ID=1000022;//Material Movement
								mMovement.setMovementDate(DateTrx);
								mMovement.setC_DocType_ID(C_DocType_ID);
								mMovement.setApprovalAmt(Env.ZERO);
								mMovement.setAD_Org_ID(AD_Org_ID);
						
								//==========Added by Shusmita on 24-01-2018 =====
								if(m_C_BPartner_ID > 0){
									mMovement.setC_BPartner_ID(m_C_BPartner_ID);
								}
								//==============++End
						
								if(cbVat.isChecked()){
									mMovement.setIsInTransit(true);
								}
								
								mMovement.setM_Warehouse_ID(ad_warehouseFrom_id);	
								//mMovement.setM_WarehouseTo_ID(ad_warehouseFrom_id);	
								//mMovement.setM_ProductionBatch_ID(M_ProductionBatch_ID);
								mMovement.set_ValueOfColumn("M_ProductionBatch_ID", M_ProductionBatch_ID);

								//mMovement.setisQAChecked(isSelectionSelected(isQAChecked));
								String isQAChecked="N";
								if(isSelectionSelected(isQAChecked))
								{
									isQAChecked="Y";
								}
									
								mMovement.set_ValueOfColumn("isQAChecked", isQAChecked);
					
								boolean isSavemMovement=mMovement.save();
								if(!isSavemMovement)
								{
									System.out.println("Movement not saved");
									is_save = false;
								}
								else
								{
									//01 Sep 09
									M_Movement_ID=mMovement.get_ID();
									DocumentNo = mMovement.getDocumentNo();
								}
								info=info+"[MovementRef:"+mMovement.getDocumentNo()+"] \n";
								isMovementCreated=true;
							}
					
					WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
					BigDecimal movementQty=(BigDecimal)movQty.getValue();
					
					
					Vector productLine=(Vector)productList.get(i);
					Integer production_ID = (Integer)productLine.get(5);
					Integer attr_ID = (Integer)productLine.get(6);
					
					attributeset=this.product_AttributeIns_ID(M_Product_ID, m_locatorfrom_id,attr_ID );
					System.out.println(attributeset);
					String m_attributesetInsFromId_str=null;
					int m_locatorFrom_id=0;
					BigDecimal movqty=Env.ZERO;
					BigDecimal remqty=movementQty;
					Boolean isEnter=true;
					
					for(int j=0;(j < attributeset.size())&&(isEnter==true);j++)
					{
						Vector attribute_set=(Vector)attributeset.get(j);
						BigDecimal lineqty=(BigDecimal)attribute_set.get(2);
						M_AttributeSetInstance_ID = (Integer)attribute_set.get(1);
						//m_locatorFrom_id=(Integer)attribute_set.get(0);
						if(remqty.compareTo(lineqty)==1){
							isEnter=true;
							movqty= lineqty;
							remqty=remqty.subtract(lineqty);
						}//
						else{
							isEnter=false;
							movqty= remqty;
						}//
					
					int M_AttributeSetInstanceTo_ID=0;
					M_AttributeSetInstanceTo_ID=M_AttributeSetInstance_ID;
							
					getLocatorTo(AD_Org_ID);
					System.out.println(locatorTo_ID);
					m_locatorFrom_id = m_locatorfrom_id;
					String mMovemenDocumentNo="";
					if(mMovement !=null)
					{
						mMovemenDocumentNo=mMovement.getDocumentNo();
					}
					
					MMovementLine mMovementLine=null;
					if(MovementQty.compareTo(Env.ZERO)==1 && is_save == true)
					{	
						mMovementLine=new MMovementLine(mMovement);
						mMovementLine.setM_Product_ID(M_Product_ID);
						mMovementLine.setM_Locator_ID(m_locatorFrom_id);
	
						mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
						mMovementLine.setM_LocatorTo_ID(locatorTo_ID);
						mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);

						mMovementLine.setMovementQty(movqty);
						mMovementLine.setAD_Org_ID(AD_Org_ID);
						mMovementLine.setTargetQty(Env.ZERO);
						mMovementLine.setConfirmedQty(Env.ZERO);

						mMovementLine.set_ValueOfColumn("M_ProductionBatch_ID", M_ProductionBatch_ID);
						mMovementLine.set_ValueOfColumn("M_Production_ID", production_ID);
						String isQAChecked="N";
						if(isSelectionSelected(isQAChecked))
						{
							isQAChecked="Y";
						}
							
						mMovementLine.set_ValueOfColumn("isQAChecked", isQAChecked);
						
						boolean isSavemMovementLine=mMovementLine.save();
						if(!isSavemMovementLine)
						{
							System.out.println("MovementLine not saved");
							is_save = false;
						}
					}
					int mMovementLine_LineNo=0;
					if(mMovementLine !=null)
					{
						mMovementLine_LineNo=mMovementLine.getLine();
					}
					
					//===================second move================//
					if(is_save == true )
					{
						if(!isSecondMovementCreated)
						{
							umMovement = new MMovement (Env.getCtx(), 0, get_TrxName());
							//description="Icecream Product Movement-"+now;
							if(moveType !=null && moveType.isEmpty()) {
								umMovement.setDescription(descriptn);
							}else if(moveType !=null && !moveType.isEmpty()) {
								umMovement.setDescription(descriptn+"||Type="+moveType);
							}
							
							//C_DocType_ID=1000022;//Material Movement
							umMovement.setMovementDate(DateTrx);
							umMovement.setC_DocType_ID(C_DocType_ID);
							umMovement.setApprovalAmt(Env.ZERO);
							umMovement.setAD_Org_ID(AD_Org_ID);
							umMovement.setPOReference(DocumentNo);
							//==========Added by Shusmita on 24-01-2018 =====
							if(m_C_BPartner_ID > 0){
								umMovement.setC_BPartner_ID(m_C_BPartner_ID);
							}
							//==============++End
							umMovement.setM_Warehouse_ID(transit_WH_ID);	
							umMovement.setM_WarehouseTo_ID(m_warehouseTo_ID);	
							mMovement.setM_WarehouseTo_ID(transit_WH_ID);

							
							umMovement.set_ValueOfColumn("M_ProductionBatch_ID", M_ProductionBatch_ID);
							String isQAChecked="N";
							if(isSelectionSelected(isQAChecked))
							{
								isQAChecked="Y";
							}
								
							umMovement.set_ValueOfColumn("isQAChecked", isQAChecked);
							
							boolean isSavemMovement=umMovement.save();
							if(!isSavemMovement)
							{
								System.out.println("Movement not saved");
								is_save = false;
								
							
							}
							else
							{
								isSecondMovementCreated = true;
								
								if(!mMovement.save()) {
									System.out.println("Movement not saved");
									is_save = false;
								}
							}
						}
						if(is_save == true)
						{
							MMovementLine umMovementLine=null;
							if(MovementQty.compareTo(Env.ZERO)==1)
							{	
								umMovementLine=new MMovementLine(umMovement);
								umMovementLine.setM_Product_ID(M_Product_ID);
								umMovementLine.setM_Locator_ID(locatorTo_ID);
			
								umMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
								//umMovementLine.setM_LocatorTo_ID(locatorTo_ID_1);
								umMovementLine.setM_LocatorTo_ID(m_LocatorTo_ID);
								umMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
	
								umMovementLine.setMovementQty(movqty);
								umMovementLine.setAD_Org_ID(AD_Org_ID);
								umMovementLine.setTargetQty(Env.ZERO);
								umMovementLine.setConfirmedQty(Env.ZERO);
								
								umMovementLine.set_ValueOfColumn("M_ProductionBatch_ID", M_ProductionBatch_ID);
								umMovementLine.set_ValueOfColumn("M_Production_ID", production_ID);
								String isQAChecked="N";
								if(isSelectionSelected(isQAChecked))
								{
									isQAChecked="Y";
								}									
								umMovementLine.set_ValueOfColumn("isQAChecked", isQAChecked);
								
								boolean isSavemMovementLine=umMovementLine.save();
								if(!isSavemMovementLine)
								{
									System.out.println("MovementLine not saved");
									is_save = false;
								}
							}
						}
					
					}
					}
					}	//	line selected
			}	//	for all bom lines
	
			//start processes
			if(mMovement !=null && is_save == true)
			{	
				//01 Sep 09
				if(isMovementCreated)
				{	
					System.out.println("run process 1 start");
					String status = mMovement.completeIt();
					mMovement.setDocStatus(status);					
					mMovement.set_ValueOfColumn("Ref_M_Movement_ID", umMovement.get_ID());


					if(!mMovement.save()) {
						is_save = false;
					}else {
						umMovement.set_ValueOfColumn("Ref_M_Movement_ID", mMovement.get_ID());

						if(!umMovement.save()) {
							is_save = false;
						}
					}
					System.out.println("run process 1 end\n\n\n\n\n\n======================================");
										
					isSave=true;
				}
				else
				{
					info="Error :Movement Not Saved";
					isSave=false;
					is_save = false;
				}
			}
			System.out.println("WIcecreamMovement.java=====before commite 11");
			// before commit....checking....
			if(mMovement.isProcessed() && mMovement.getDocStatus().equals(mMovement.DOCSTATUS_Completed) && is_save == true)
			 {
				trx.commit();
			    isSave = true;
			    System.out.println("WIcecreamMovement.java=====commited 11");
			    //String in="<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
				isSave = true;
				print_rec_ID= mMovement.get_ID();
				//boolean ask1=FDialog.ask(m_WindowNo, form, in);
				//if(ask1)
				//{	
				//	printReport(mMovement.getDocumentNo());
				//}
			 }
			else
			{
				System.out.println("Product Movement is not saved ");
				isSave=false;
				try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					System.out.println("trx Rollback Excep"+e1.getMessage());
				}
				System.out.println("Transaction has rollbacked");
				info="<br><font color=red>Error: Document Not Saved. Please try again.</font>";

			}
		   }
		   else { // Transaction is not active
			    System.out.println("Error :Transaction: "+get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
			}	
		  }catch (Exception e)
		   {
			    System.out.println("Organization Product Movement run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage());
				isSave=false;
				System.out.println("Excep"+e.getMessage());
				try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					System.out.println("trx Rollback Excep"+e1.getMessage());
				}
				System.out.println("Transaction has rollbacked");
				//No Production order created
				info="<br><font color=red>Error: Document Not Saved. Please try again.</font>";
		   }
		   finally{
			   if(trx != null) trx.close();
		   }	
		
	}	
	
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;
	public boolean printReport(String documentno) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='KFI Challan Report' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);

			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
		}

		if (m_Name == null)
			return false;

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			para = new MPInstancePara(Env.getCtx(),instance.getAD_PInstance_ID(), 0);
			para.setParameterName("DocNO");
			//para.setP_Number(new BigDecimal(T_ProductionOrder_Trx_ID));
			para.setP_String(documentno);
			//para.setInfo(_ProductionOrder_Trx_ID);
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo,
				"AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
	} // init

	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		//System.out.println("name::"+name);
		/*
		  if (value == null) { //AD_Org_ID=0; } else {
		 */	
			if(((String)name).equals("AD_Org_ID"))
			{
				if (value == null) {
					AD_Org_ID=0;
					return;
				}
				if(value !="")
				{	
					AD_Org_ID=Integer.parseInt((""+value));
					
					KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
					wareHouseField.removeAllItems();
					locatorField.removeAllItems();
					dispose();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
						//moveWarehouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}					
				}
				else
				{
					AD_Org_ID=0;
				}
			}
			else if(((String)name).equals("AD_OrgTo_ID"))
			{
				
				if (value == null) {
					AD_OrgTo_ID=0;
					m_warehouseTo_ID=0;
					KeyNamePair[] wareHouseKeytoNamePair = getWareHousesto(""+AD_OrgTo_ID);
					wareHousetoField.removeAllItems();
					for (int i = 0; i < wareHouseKeytoNamePair.length; i++)
					{
						wareHousetoField.appendItem(wareHouseKeytoNamePair[i].getName(), wareHouseKeytoNamePair[i]);
						
					}					
					locatortoField.removeAllItems();
					m_LocatorTo_ID=0;
					return;
				}
				
				
				if(value !="")
				{	
					AD_OrgTo_ID=Integer.parseInt((""+value));
					
					m_warehouseTo_ID=0;
					KeyNamePair[] wareHouseKeytoNamePair = getWareHousesto(""+AD_OrgTo_ID);
					wareHousetoField.removeAllItems();
					for (int i = 0; i < wareHouseKeytoNamePair.length; i++)
					{
						wareHousetoField.appendItem(wareHouseKeytoNamePair[i].getName(), wareHouseKeytoNamePair[i]);
						
					}					
					locatortoField.removeAllItems();
					m_LocatorTo_ID=0;				
					
					createMainPanel();
					enableOK();
					
				}
				else
				{
					AD_OrgTo_ID=0;
					
					m_warehouseTo_ID=0;
					KeyNamePair[] wareHouseKeytoNamePair = getWareHousesto(""+AD_OrgTo_ID);
					wareHousetoField.removeAllItems();
					for (int i = 0; i < wareHouseKeytoNamePair.length; i++)
					{
						wareHousetoField.appendItem(wareHouseKeytoNamePair[i].getName(), wareHouseKeytoNamePair[i]);
						
					}					
					locatortoField.removeAllItems();
					m_LocatorTo_ID=0;
				}
			}
			else if(((String)name).equals("M_Warehouse_ID"))
			{

				ad_warehouseTo_id=Integer.parseInt((""+value));
				
				/*Blocked by priyanka*/
				/*	
				if(ad_warehouseTo_id >0)
				{
					KeyNamePair[] keyNamePair = getLocators(""+ad_warehouseTo_id);
					locatorToField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						locatorToField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
				*/
			}
			else if (name.equals("C_BPartner_ID"))
			{
				m_C_BPartner_ID=0;
				bpartnerSearch.setValue(value);
				if(value !=null)
				{
					m_C_BPartner_ID = ((Integer)value).intValue();
				}
			}
		
			else if (("" + name).equals("M_Production_ID")) {

				productionIDlist = "";

				if (value != null) {
					productionIDlist = "" + value;
				}
				System.out.println("========productionIDlist    : " + productionIDlist);

				createMainPanel();
				enableOK();
			}

		
		
		
	}   //  vetoableChange
	
	
	/**
	 *  Check if the accounting period is opened/closed
	 *  
	 *  @author Muntasim
	 *  @date 23 May 09
	 */
	private String isPeriodOpen() throws Exception
	{
		//Muntasim 20 May
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement))
		{
			isPeriodOpen = "Error : PeriodClosed ";
			
		}
		return isPeriodOpen;
	}
	
	  /*
	 * @date 17 June 09
	 */
	public int getStatusID()
	{
		return statusID;
	}
	
	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id)
	{
		statusID=status_id;
	}




	/**
	 *  Check if Line is created
	 *  
	 *  @author Muntasim
	 *  @date 01 Sep 09
	 */
	private boolean isLineCreated(int headerId) throws Exception
	{
		boolean isCreated=false;

		StringBuffer sql = new StringBuffer("");
		sql.append(
				"SELECT"+ 
				" M_MovementLine_ID "+
				" FROM M_MovementLine"+
				" WHERE " +
				" M_Movement_ID="+headerId+"" +
				"");
		//System.out.println("isLineCreated sql::"+sql.toString());
		//log.fine("isLineCreated SQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					isCreated=true;
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return isCreated;
	}
	
	/*
	 * @date 01 Sep 09
	 * Delete alll the records as an error has been occured.
	 * 
	 */
	private boolean deleteAllRecords() throws Exception 
	{
		boolean retVal=false;
		try
		{
			String sql="";
			sql = " DELETE  FROM M_MovementLine "
				+ " WHERE M_Movement_ID in "
				+ "("+M_Movement_ID+")";
			System.out.println("sql::"+sql);
			DB.executeUpdate(sql, null);
			sql = " DELETE  FROM M_Movement"
				+ " WHERE M_Movement_ID in "
				+ "("+M_Movement_ID+")";
			System.out.println("sql::"+sql);
			DB.executeUpdate(sql, null);
		}
		catch (Exception e)
		{
			System.out.println(e.getMessage());
		}
		return retVal;
	}
	
	/*
	 * @date 11 Aug 09
	 */
	public int getOrgID()
	{
		return orgID;
	}
	
	/*
	 * @date 11 Aug 09
	 */
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}
	
	
	/*
	 * Muntasim 
	 * 21 Dec 09
	 * 
	 */
	public void clearSelection()
	{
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
		
		if(summaryRow !=null)
		{
			summaryRow.getChildren().clear();
		}
		
		if(summaryRows !=null)
		{
			summaryRows.getChildren().clear();
		}
		
		if(productListPanel !=null)
		{
			productListPanel.getChildren().clear();
		}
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
	
	private ArrayList product_AttributeIns_ID(int m_pro_ID){

		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1="";
		
		BigDecimal zero=Env.ZERO;
		sql = new StringBuffer("");
		sql.append( "SELECT s.M_Locator_ID,asi.M_AttributeSetInstance_ID, " +
				"coalesce(sum(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand  end) ,0)  AS QtyAvailable  " +
				"FROM  m_warehouse w JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) JOIN M_Storage s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
				" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				"WHERE w.AD_Org_ID= " +AD_Org_ID +
				" AND w.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +m_pro_ID +
				" AND l.m_warehouse_id=" +ad_warehouseFrom_id +
				//" and asi.M_AttributeSetInstance_ID!=0"+
				"  and s.qtyonhand!=0 "+
				" group by s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate " +
				"order by asi.guaranteedate");


		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					if(rs.getBigDecimal(3).compareTo(Env.ZERO)==1)
					{
						Vector<Object> line = new Vector<Object>();
						
						line.add(rs.getInt(1));
						line.add(rs.getInt(2));
						line.add(rs.getBigDecimal(3));
				
						System.out.println("order Product----------------------"+line);						
						data.add(line);
					}
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return data;
	
	}
	
	private ArrayList product_AttributeIns_ID(int m_pro_ID, int loc_ID, int attr_ID){

		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1="";
		
		BigDecimal zero=Env.ZERO;
		sql = new StringBuffer("");
		sql.append( "SELECT s.M_Locator_ID,asi.M_AttributeSetInstance_ID, " +
				"coalesce(sum(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand  end) ,0)  AS QtyAvailable  " +
				"FROM  m_warehouse w JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) JOIN M_Storage s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
				" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				"WHERE w.AD_Org_ID= " +AD_Org_ID +
				" AND w.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +m_pro_ID +
				" AND l.m_warehouse_id=" +ad_warehouseFrom_id +
				//" and asi.M_AttributeSetInstance_ID!=0"+
				"   and s.M_Locator_ID = "+loc_ID
				+ " and s.M_AttributeSetInstance_ID = "+attr_ID
				+ " and s.qtyonhand!=0 "+
				" group by s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate " +
				"order by asi.guaranteedate");


		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					if(rs.getBigDecimal(3).compareTo(Env.ZERO)==1)
					{
						Vector<Object> line = new Vector<Object>();
						
						line.add(rs.getInt(1));
						line.add(rs.getInt(2));
						line.add(rs.getBigDecimal(3));
				
						System.out.println("order Product----------------------"+line);						
						data.add(line);
					}
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return data;
	
	}
	
	private void getLocatorTo(int warehouse_id)
	{
		//String sql = "" +"select m_locator_id from m_locator where m_warehouse_id="+warehouse_id;
		String sql = " " +
				" SELECT m_locator.m_locator_id,m_locator.value ,m_locator.m_warehouse_id from m_locator "+
				" join m_warehouse  on (m_warehouse.m_warehouse_id = m_locator.m_warehouse_id) "+
				" where m_warehouse.isintransit = 'Y' and m_warehouse.ad_org_id = '"+AD_Org_ID+"'" +
				" order by m_locator.value";
		System.out.println(sql);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				locatorTo_ID=rs.getInt(1);
				transit_WH_ID= rs.getInt(3);
			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}	
	}
	
	private int  getDocType(String Name)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int C_Doctype_ID =0;
		String sql = ""
			+"SELECT C_Doctype_ID  FROM  C_Doctype  " +
					" WHERE  isActive='Y' and  name='"+Name+"' "
					+ " and AD_Client_ID="+AD_Client_ID
				//	+" ORDER BY name"
					+ " ";	//17 June 09
					
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				C_Doctype_ID=rs.getInt(1);
			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		
		return C_Doctype_ID;
	}
	
	public boolean printReport(int  doc_ID, String reportname) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='"+reportname+"'";;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);

			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
		}

		if (m_Name == null)
			return false;

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			para = new MPInstancePara(Env.getCtx(),instance.getAD_PInstance_ID(), 0);
			para.setParameterName("T_Requisition_ID");
			para.setP_Number(doc_ID);
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		m_pi.setRecord_ID(doc_ID);

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo,
				"AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
	} // init
	
	private KeyNamePair[] getMFGOrders(int ad_warehouseFrom_id, int locatorfrom_ID ) {
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		int loginWarHouse = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sql = null;
		
		sql = "select distinct p.m_productionbatch_ID ,\n"
				+ " pdoc.documentno || '-' || coalesce(pdoc.batchdocumentno ,'No Batch')|| '-' || code || '-' ||product as doc\n"
				+ " from(\n"
				+ "	select  mm2.m_productionbatch_id , p.name as product, p.value as code\n"
				+ "	 from\n"
				+ "	 	m_movement mm \n"
				+ "	 	join m_movementline mm2 on(mm2.m_movement_id = mm.m_movement_id)\n"
				+ "	 	join m_production mp on (mp.m_production_id = mm2.m_production_id)\n"
				+ "	 	join m_product p on(mm2.m_product_id=p.m_product_id)\n"
				+ "	 	join m_productionbatch mp2 on (mp2.m_productionbatch_id = mm2.m_productionbatch_id) 	\n"
				+ "	where mm2.isactive ='Y' and mm.docstatus in ('CO','CL') "
				+ " and mm.m_warehouseto_id = "+ad_warehouseFrom_id+"\n"
				+ "	  and mm2.m_locatorto_ID = "+locatorfrom_ID+"  	\n"
				//+ " and mp2.m_productionbatch_id in ( select coalesce(m_productionbatch_id,0) from LT_InLine ) "
				+ " and mp2.m_productionbatch_id in (select \n"
						+ "	coalesce(m_productionbatch_id,0) \n"
						+ "from\n"
						+ "	lt_inline li\n"
						+ "	join lt_sampleregistration ls on (ls.lt_sampleregistration_id = li.lt_sampleregistration_id)\n"
						+ "	join lt_analysis la on(la.lt_sampleregistration_id = ls.lt_sampleregistration_id)\n"
						+ "where \n"
						+ "	li.isactive ='Y'  and ls.isactive ='Y' and la.isactive ='Y'\n"
						+ "	and la.Status='P' ) "	
				+ " ) as p \n"
				+ " join m_productionbatch pdoc on(pdoc.m_productionbatch_ID = p.m_productionbatch_ID)\n"
				+ " where pdoc.m_productionbatch_ID in "
				+ " (\n"
				+ "	select \n"
				+ "		m_productionbatch_id \n"
				+ "	from\n"
				+ "	(\n"
				+ "		select \n"
				+ "			mp.m_productionbatch_ID ,coalesce((select coalesce (sum(ms.qtyonhand),0) from m_storageonhand ms\n"
				+ "		where m_locator_id = "+m_locatorfrom_id+" and m_product_id =  mp.m_product_id and ms.m_attributesetinstance_id = mln.m_attributesetinstance_id),0) avlQty\n"
				+ "		from \n"
				+ "			m_production mp \n"
				+ "			join M_ProductionLine mln on(mln.M_Production_ID = mp.M_Production_ID and mln.M_Product_ID  = mp.m_product_id and movementqty > 0 )\n"
				+ "		join m_product p on(mp.m_product_id=p.m_product_id)\n"
				+ "		where mp.m_productionbatch_id  > 0 and p.M_Product_Category_ID in \n"
				+ "					(\n"
				+ "					  select M_Product_Category_ID from M_Product_Category where name in ('Finished Goods')\n"
				+ "					)\n"
				+ "	) q\n"
				+ "	where avlqty > 0\n"
				+ ") "
				+ " order by doc  ";
			
				/*
				 * "select distinct p.m_productionbatch_ID ," +
				 * " pdoc.documentno || '-' || coalesce(mfgno,'No Batch')|| '-' || code || '-' ||product as doc\n"
				 * + " from(\n" +
				 * "select pbl.m_productionbatch_ID,pbl.m_productionbatchLine_id,pbl.m_product_id, "
				 * +
				 * " pbl.batchdocumentno as mfgno,p.name as product,pbl.qtyordered,pbl.productionqty"
				 * // + " ,(pbl.qtyordered-pbl.productionqty) as raminqty\n" +
				 * " , coalesce( pbl.productionqty,0) as remainqty\n" + " , p.value as code" +
				 * " from m_productionbatchline pbl\n" +
				 * " join m_product p on(pbl.m_product_id=p.m_product_id)\n" +
				 * " where pbl.isactive ='Y'  and pbl.batchdocumentno is not null" +
				 * " and pbl.IsComplete ='N' \n" +
				 * " and pbl.M_locator_ID in (select M_locator_ID from M_locator where m_warehouse_ID = "
				 * +ad_warehouseFrom_id + " )" + " ) as p \n" +
				 * " join m_productionbatch pdoc on(pdoc.m_productionbatch_ID = p.m_productionbatch_ID)\n"
				 * + " where remainqty>0\n" + " order by doc ";
				 */
		System.out.println("getMFGOrders::sql" + sql);
		return DB.getKeyNamePairs(sql, true);
	} // getMFGOrders.
	
	private int getref(String name) {
		int r_ID = 0;

		String sql2 = " select AD_reference_ID from AD_reference where name ='" + name + "' ";

		ResultSet rs2 = null;
		PreparedStatement pstmt2 = null;

		pstmt2 = DB.prepareStatement(sql2.toString(), null);
		try {
			rs2 = pstmt2.executeQuery();
			while (rs2.next()) {
				r_ID = rs2.getInt(1);
			}
			rs2.close();
			pstmt2.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return r_ID;
	}
	
	public ArrayList getProductListFromProduction(int AD_Org_ID,int m_locatorfrom_id)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//int M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
				

		sql = new StringBuffer("");
		sql.append(
		"  select mp2.m_product_id , mp2.value , mp2.name, \n"
		+ "  coalesce((select coalesce (sum(ms.qtyonhand),0) from m_storageonhand ms \n"
		+ "   where m_locator_id = "+m_locatorfrom_id+" and m_product_id =  mp2.m_product_id and ms.m_attributesetinstance_id = mln.m_attributesetinstance_id),0) qtyonhand\n"
		+ "   , mp.productionqty,mp.m_production_id , row_number() over(order by mp.m_production_id) as row_1 "
		+ " , mln.m_attributesetinstance_id\n"
		+ " , coalesce( (select  coalesce (sum(mm2.movementqty),0)\n"
		+ "	 from\n"
		+ "	 	m_movement mm \n"
		+ "	 	join m_movementline mm2 on(mm2.m_movement_id = mm.m_movement_id)\n"
		+ "	 	join m_production mpp on (mpp.m_production_id = mm2.m_production_id)\n"
		+ "	 	join m_product p on(mm2.m_product_id=p.m_product_id)\n"
		+ "	 	join m_productionbatch mp2 on (mp2.m_productionbatch_id = mm2.m_productionbatch_id) 	\n"
		+ "	where mm2.isactive ='Y' and mm.docstatus in ('CO','CL' ) "
		+ "	  and mm2.m_locator_ID = "+m_locatorfrom_id+"  \n"
		+ "	  and mm2.isqachecked ='Y' and mp2.m_productionbatch_id = mp.m_productionbatch_id \n"
		+ "	  and mpp.m_production_id = mp.m_production_ID) ,0) as qacheck  "
		+ " , coalesce( (select  coalesce (sum(mm2.movementqty),0)\n"
		+ "	 from\n"
		+ "	 	m_movement mm \n"
		+ "	 	join m_movementline mm2 on(mm2.m_movement_id = mm.m_movement_id)\n"
		+ "	 	join m_production mpp on (mpp.m_production_id = mm2.m_production_id)\n"
		+ "	 	join m_product p on(mm2.m_product_id=p.m_product_id)\n"
		+ "	 	join m_productionbatch mp2 on (mp2.m_productionbatch_id = mm2.m_productionbatch_id) 	\n"
		+ "	where mm2.isactive ='Y' and mm.docstatus in ('CO','CL' )"
		+ " and mm2.isqachecked ='N' "
		+ "	  and mm2.m_locatorto_ID = "+m_locatorfrom_id+"  \n"
		+ "	   and mp2.m_productionbatch_id = mp.m_productionbatch_id \n"
		+ "	  and mpp.m_production_id = mp.m_production_ID) ,0) as moveqty  "
		+ ""
		+ "from m_production mp \n"
		+ "  join m_product mp2 on (mp2.m_product_id = mp.m_product_id)"
		+ " join M_ProductionLine mln on(mln.M_Production_ID = mp.M_Production_ID and mln.M_Product_ID  = mp.m_product_id and movementqty > 0 ) \n"
		+ "  where mp.isActive ='Y' and mp2.isActive ='Y' "
		+ " and mp.m_production_id in ("+productionIDlist+")"
		+ " order by mp.documentno " +
		 "");

		System.out.println("getProductListWithOutAttribute sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
				    line.add(new Boolean(false));       //  line0-Selection===================0
					KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(3));//--product id,name
					line.add(pp);                                                //===========line1[product key pair]
					line.add(rs.getBigDecimal(4));      //  3-Qty available    		//================line2[available qty]
					line.add(rs.getInt(7));
					
					line.add(rs.getBigDecimal(5));
					line.add(rs.getInt(6));
					line.add(rs.getInt(8));
					line.add(rs.getBigDecimal(9));
					line.add(rs.getBigDecimal(10));
					data.add(line);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		//System.out.println("data::"+data);
		return data;
	}

}