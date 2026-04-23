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
import java.sql.Date;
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
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovementLine;
import org.sysnova.general.model.MMovementExt;
import org.sysnova.general.model.MMovementLineExt;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.model.MUser;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;


public class WMFGMaterialReceive extends CustomViewFormFactory implements IFormController,EventListener,ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WMFGMaterialReceive.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList numberBox = new ArrayList();
	private ArrayList LeftQtyBox = new ArrayList();
	private ArrayList DocNoBox = new ArrayList();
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
	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	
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
	
	/**	List of Mov Qty quantities		*/
	private ArrayList<Textbox>		m_MovQtyList = new ArrayList<Textbox>();
	private String info="";
	
	private Listbox wareHouseField = new Listbox();

	ArrayList productList =new ArrayList();
	
	//Grid productLayout = GridFactory.newGridLayout();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	
	Row productRow=null;
	Row productColRow=null;
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id=0;
	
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
	private Listbox moveWarehouseField = new Listbox();

	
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
	private Listbox locatorField = new Listbox();
	int ad_warehouseFrom_id=0;
	
	private Label sentDocNoLabel = new Label("Receive Doc No for selection");
	//private Textbox sentDocNoField = new Textbox();
	private Listbox movementDocField = new Listbox();
	int m_M_Movement_ID=0;
	/////////////////////////////////////////////////////////////
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	public ADForm getForm() {
	return form;
	}
	private WEditor orgField;
	private int print_rec_ID=0;
	private ArrayList move_IDlist = new ArrayList();
	/////////////////////////////////////////////////////////////
	
	public WMFGMaterialReceive()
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
			 /*if(StatusID==0)
			 {
				 String sms="Don't Login with * Organization"; 
				FDialog.warn(m_WindowNo,sms, "Error");
				return ;
				 
			 }*/
			 //else{
				 createSelectionPanel();
				 createMainPanel();
			 //}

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
		
		
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 3660, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		
		//MLookup orgLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 3660, DisplayType.TableDir);
		//orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false, true);
		//orgField.addValueChangeListener(this);
		
		//AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		orgField.setValue(AD_Org_ID);
		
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
	    }*/
		 
		 //if(AD_Org_ID!=0)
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
		 
		
		
	}   //  dynParameter


	/**************************************************************************
	 * 	Create Selection Panel
	 */
	
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Organization"); //17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		//locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		//dateLabel.setText(Msg.getMsg(Env.getCtx(), "Movement Date"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Receive Date"));
		wareHouseLabel.setValue("Warehouse");
		locatorLabel.setValue("Location");
		Caption caption = new Caption("Location Selection"); //01 Aug 09

		Rows rows = null;
		Row row1 = null;
		//Grid parameterLayout = GridFactory.newGridLayout();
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
		MOrg Org = new MOrg(Env.getCtx(),AD_Org_ID,null);
		//orgField.set
		//orgField.setValue(Org.getName());
		row1.appendChild(orgLabel);
		row1.appendChild(orgField.getComponent());
		//row1.appendChild(orgField);
		orgLabel.setStyle("font-weight:bold;");
		
	
		//Date
		//row1.setSpans("1,1,1,3");
		row1.appendCellChild(dateLabel);
		dateLabel.setStyle("font-weight:bold;");
		row1.appendChild(dateField.getComponent());
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");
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
		row1.appendChild(wareHouseLabel);
		row1.appendChild(wareHouseField);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		row1.appendChild(wareHouseLabel);
		row1.appendChild(wareHouseField);
		wareHouseField.setWidth("98%");
		wareHouseLabel.setStyle("font-weight:bold;");
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		KeyNamePair[] locatorKeyNamePair = getLocators(""+ad_warehouseFrom_id);
		locatorField.setRows(1);
		locatorField.setMold("select");
//		locatorField.setName("selectionLicator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendChild(locatorLabel);
		row1.appendChild(locatorField);
		locatorField.setWidth("98%");
		locatorLabel.setStyle("font-weight:bold;");
		locatorField.addEventListener(Events.ON_SELECT, this);
		
		//=============Added by Shusmita on 10-03-2018=============
		row1.appendChild(sentDocNoLabel);
		sentDocNoLabel.setStyle("font-weight:bold;");
		KeyNamePair[] moveKeyNamePair = getMoveDocList(m_locatorfrom_id);
		movementDocField.setRows(1);
		movementDocField.setMold("select");
		for (int i = 0; i < moveKeyNamePair.length; i++)
		{
			movementDocField.appendItem(moveKeyNamePair[i].getName(), moveKeyNamePair[i]);			
		}
		row1.appendChild(movementDocField);
		movementDocField.addEventListener(Events.ON_SELECT, this);
		movementDocField.setWidth("98%");
		/*row1.appendChild(sentDocNoField);
		sentDocNoField.setWidth("98%");
		sentDocNoField.addEventListener(Events.ON_CHANGE,this);
		*/
		
		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");
		//parameterLayout2.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows(); 
		
		
		row1 = rows.newRow();
		row1 = rows.newRow();
		//row1.setSpans("1,5");
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		Label Desc =new Label();
		Desc.setValue("Description:");
		Desc.setStyle("");
		row1.appendChild(Desc);
		description.setMultiline(true);
		row1.appendChild(description);
		Desc.setStyle("font-weight:bold;");
		description.setStyle("width:950px;height:100%;left:0%");
		parameterLayout2.setVisible(true);
		
		//mainLayout
		//	Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel
	
	
	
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
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,name  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+AD_Org_ID
					+" AND value not like '%Godown%'"  // 13 June 10
					+" ORDER BY Value";//17 June 09
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	
	}	
	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	//	getWareHouses

	private KeyNamePair[] getWareHouseTo(String orgId)
	{
		int M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""+
			" SELECT "+
			" m_warehouse_id,c.value"+ 
			" FROM "+ 
			" m_warehouse c "+ 
			" WHERE c.m_warehouse_id != " +M_Warehouse_ID+ 
			" and c.name like '%Depot%' and c.isActive='Y'"+
			" AND AD_Client_ID="+AD_Client_ID+
			" order by c.value"
			;
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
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
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		//attributeset.clear();
		//m_attributesetInsFromList.clear();
		//m_locatorList.clear();
		m_MovQtyList.clear();
		m_attributesetInsList.clear();  //my codde 28 aug aded this line
		summaryMap.clear();
		LeftQtyBox.clear();
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Waiting Products"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		m_productLine=0;
		Object orgFieldValue = orgField.getValue();
		
		if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
		{
			if(AD_Org_ID >0)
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
		if(LeftQtyBox != null)
		{
			LeftQtyBox.clear();
		}

		productList.clear();
		//productList=this.getProductListWithOutAttribute(m_locatorfrom_id);
		productList=this.getProductListofMovement(m_locatorfrom_id, m_M_Movement_ID);

		if(productList !=null && productList.size()>0)
		{
			productColRow =productRows.newRow();
			productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
			
			Label t=new Label("SL#");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,1);
			
			t=new Label("Select");
			t.setStyle("font-weight:bold");
			//productColRow.appendCellChild(t,1);
			
			t=new Label("Product Code");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,1);

			t=new Label("Product Name");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,3);
			
			t=new Label("UOM");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,1);
			
			t=new Label("Attribute");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,3);
			
			t=new Label("Available Qty");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,1);

			/*
			t=new Label("Movement Quantity");
			t.setStyle("font-weight:bold");
			productColRow.appendChild(t);
			
			//productColRow.appendCellChild(t);
			
			
			t=new Label("Left Quantity");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t);
			*/
			
			/*
			t=new Label("Received DocNo" );
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t);
			*/
			
			t=new Label("From Location");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Sent Document No");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,1);
			
			t=new Label("Sent Date");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,2);
		
	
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

	
	public ArrayList getProductListWithOutAttribute(int m_locatorfrom_id)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");

				sql = new StringBuffer("");
				/*sql.append(
				"SELECT"+ 
				" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
				" s.M_Locator_ID, "+// 4
				" sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0)) AS QtyAvailable" + //5  19 Nov 09
				" FROM M_Storage s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				"join m_product_category cc  ON (cc.m_product_category_ID=p.m_product_category_ID)"+
				" WHERE " +
				"s.AD_Org_ID="+AD_Org_ID+" AND l.m_warehouse_id="+ M_Warehouse_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
				 " and cc.m_product_category_id in (  select m_product_category_id "+
				"from m_product_category where m_product_category_parent_id in " +
				"( select m_product_category_id from m_product_category  where  name like 'Ice cream FG BOX'  ) )"+		
				 " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID" +
				 " HAVING sum (s.QtyOnHand-s.QtyReserved) > 0" +
				 " order by p.Value" +
				 "");*/
				sql.append("" +
					" select Distinct p.m_product_id,p.Value,p.Name,mvl.movementqty,wh.name as from_loc" +
					" ,loc1.value as to_loc,mv.documentno as doc_no,mv1.documentno as linked_doc" +
					" ,mv.m_movement_id,cast(mv.movementdate as date) as movementdate" +
					" ,mvl.m_movementline_id, "+
					" DENSE_RANK() OVER (ORDER BY  mvl.m_movementline_id) AS sl "+
					" from m_movementline mvl" +
					" join m_movement  mv on (mv.m_movement_id = mvl.m_movement_id)" +
					" join m_product  p on (p.m_product_id = mvl.m_product_id)" +
					" join m_movement  mv1 on (mv1.documentno = mv.poreference)" +
					" join m_movementline  mvl1 on (mvl1.m_movement_id = mv1.m_movement_id)" +
					" join m_locator  loc on (loc.m_locator_id = mvl1.m_locator_id)" +
					" join m_locator  loc1 on (loc1.m_locator_id = mvl.m_locatorto_id)" +
					" join m_warehouse  wh on (wh.m_warehouse_id = loc.m_warehouse_id)" +
					" where mvl.m_locatorto_id = "+m_locatorfrom_id+" and mv.docstatus = 'DR'" +
					" order by mv.documentno,mvl.m_movementline_id "+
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
							line.add(rs.getBigDecimal(4));      //  3-Qty available    		//================line2[available qty]
							line.add(rs.getString(5));          //  from location
							line.add(rs.getString(7));			//doc_no
							line.add(rs.getString(8));			//linked_doc
							line.add(rs.getInt(9));				//m_movement_id
							line.add(rs.getDate(10));
							line.add(rs.getInt(12));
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
	 * 	Add ProductLine to this.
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
		
		String DocNo = (String)productLine.get(4);
		String FromLoc = (String)productLine.get(3);
		String RcvedDocNo = (String)productLine.get(5);
		Date MvDate = (Date)productLine.get(7);
		Integer row = (Integer)productLine.get(8);
		Integer line_ID = (Integer)productLine.get(9);
			
		 if (product == null)
			return;
		
		addDisplay (product,availableQty,DocNo,FromLoc,RcvedDocNo,MvDate,row,line_ID);
	}	//	addProductLine

	/**
	 * 	Add Line to Display
	 *	@param parentM_Product_ID parent product
	 *	@param M_Product_ID product
	 *	@param bomType bom type
	 *	@param name name
	 *	@param lineQty qty
	 */

	WNumberEditor leftQty=null;
	private void addDisplay (MProduct product,BigDecimal availableQty,String DocNo,
			String FromLoc,String RcvedDocNo,Date MvDate,Integer row, int line_ID)
	{
		productRow =productRows.newRow();
		//select 
		
		if(row%2==0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		Label labelrow= new Label (row.toString());
		productRow.appendCellChild(labelrow,1);
		
		boolean selected = true;
		String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		//productRow.appendCellChild(cb,1);

		//	Add to List & display
		int M_Product_ID=product.get_ID();
		String productName=product.getName();
		m_productList.add (new Integer(M_Product_ID));
		
		//add product Name

		Label label = new Label(product.getValue());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label,1);

		Label label1 = new Label(product.getName());
		productRow.appendCellChild(label1,3);
		
		int C_Uom_ID = product.getC_UOM_ID();
		MUOM uom = new MUOM(Env.getCtx(),C_Uom_ID,null);
		
		Label label2 = new Label(uom.getName());
		productRow.appendCellChild(label2,1);
				
		//======================
		Label t= new Label("");
		MMovementLineExt ln = new MMovementLineExt(Env.getCtx(), line_ID, null);
		MAttributeSetInstance atr = new MAttributeSetInstance(Env.getCtx(), ln.getM_AttributeSetInstanceTo_ID(), null);
		if(atr.getDescription() != null) {
			t.setValue(""+atr.getDescription());
			productRow.appendCellChild(t,3);
		}else {
			productRow.appendCellChild(t,3);
		}
		
		//=====================

		availableQty.setScale(3,BigDecimal.ROUND_DOWN);				
		df.setMaximumFractionDigits(3);
		df.setMinimumFractionDigits(2);
		df.setGroupingUsed(false);
		String available_qty=df.format(availableQty);
		System.out.println(available_qty);
		Label labelAvailableQty= new Label (available_qty);
		productRow.appendCellChild(labelAvailableQty,1);
		m_AvlQtyList.add(available_qty);
		
		/*
		WNumberEditor movQty = new WNumberEditor("productAmt", false, false, true, DisplayType.Quantity, "");
		movQty.setReadWrite(false);
		productRow.appendChild(movQty.getComponent());
		movQty.addValueChangeListener(this);
		numberBox.add(movQty);
		
		//left qty
		leftQty = new WNumberEditor("leftproductAmt", false, false, true, DisplayType.Quantity, "");
		leftQty.setReadWrite(false);
		productRow.appendChild(leftQty.getComponent());
		LeftQtyBox.add(leftQty);
		*/
		
		//numberBox.add(leftQty);
		
		
		//add doc_no
		//Label Doclabel = new Label(DocNo);
		//productRow.appendChild(Doclabel);
		DocNoBox.add(DocNo);
		
		//add fromlocation
		Label FromLoclabel = new Label(FromLoc);
		productRow.appendCellChild(FromLoclabel,2);
		
		//rcved Doc NO
		Label RcvedDoclabel = new Label(RcvedDocNo);
		productRow.appendCellChild(RcvedDoclabel,1);
		
		Label MvDatelabel = new Label(MvDate.toString());
		productRow.appendCellChild(MvDatelabel,2);
		
		/*
		if(availableQty.signum()!=1)
		{
			cb.setEnabled(false);
			movQty.setReadWrite(false);
		}
		*/
		
		
	/*	else
		{
	
				//14 Oct 09
				Vector v=new Vector();
				BigDecimal sumQty=Env.ZERO;
				BigDecimal qty2=availableQty;
				if(summaryMap.containsKey(""+M_Product_ID))
				{
					v=(Vector)summaryMap.get(""+M_Product_ID);
					BigDecimal qty1=Env.ZERO;
					qty1=(BigDecimal)v.get(1);
					sumQty=qty1.add(qty2);
					v.set(1,sumQty);
				}
				else
				{
					sumQty=qty2;
					v.add(0, product.getValue());
					v.add(1,sumQty);
					summaryMap.put(""+M_Product_ID, v);
				}
			
		}*/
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
		}
		else if(source == locatorField)
		{
			m_locatorfrom_id=0;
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
			m_M_Movement_ID=0;
			KeyNamePair[] moveKeyNamePair = getMoveDocList(m_locatorfrom_id);
			movementDocField.removeAllItems();
			for (int i = 0; i < moveKeyNamePair.length; i++)
			{
				movementDocField.appendItem(moveKeyNamePair[i].getName(), moveKeyNamePair[i]);			
			}
			createMainPanel();
			enableOK();
			/*
			if((orgFieldValue != null && orgFieldValue.toString().length() > 0) && m_locatorfrom_id>0)
			{
				createMainPanel();
				enableOK();
			}
			*/
		}
		else if(source ==movementDocField) {
			m_M_Movement_ID=0;
			ListItem listitemLocator = movementDocField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			Object locatorFieldvalue=null;
			//locatorField.removeAllItems();
			dispose();
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				m_M_Movement_ID=Integer.valueOf( locatorFieldvalue+"").intValue();	
			}
			createMainPanel();
			enableOK();
		}
		/*else if (source == sentDocNoField)
		{
			String docNo=(String)sentDocNoField.getValue();
			
			for (int i=0; i<m_selectionList.size() ; i++)
			{	
				Checkbox sb=(Checkbox)m_selectionList.get(i);
				
				Vector prLine=(Vector)productList.get(i);
				String RcvedDocNo = (String)prLine.get(5);
				
				if(docNo.equals(RcvedDocNo)){
					sb.setSelected(true);
				}
				else{
					sb.setSelected(false);
				}
				
			}
		}
		*/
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

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void move_isCheck()
	{
		try 
		{
			//Muntasim 23 May 09
			String isPeriodOpen=isPeriodOpen();
			if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
			{
				isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered=false;// 29 July 09
				return ;
			}
			
			if(m_M_Movement_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Sent Doc No not selected ");
				isEntered=false;// 29 July 09
				return ;
			}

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
							//"<td BGCOLOR='#33FFCC'><font size=1>Movement Quantity</font></td>" +
							"<td BGCOLOR='#33FFCC'><font size=1>DocNo</font></td>" +
						"</tr>";
			
			
			
			//  Locator To
			int M_WareHouseTo_ID =0;
			Object moveWarehouseFieldvalue =null;
			ListItem moveOrgFieldvalueListitem =moveWarehouseField.getSelectedItem();
			KeyNamePair moveOrgKeyNamePair = null;
			if (moveOrgFieldvalueListitem != null)
			{
				moveOrgKeyNamePair = (KeyNamePair)moveOrgFieldvalueListitem.getValue();
				moveWarehouseFieldvalue= moveOrgKeyNamePair.getKey();
			}
			if(moveWarehouseFieldvalue!=null)
			{
				M_WareHouseTo_ID = Integer.valueOf( moveWarehouseFieldvalue+"").intValue();
			}

			
			/*
			if(M_WareHouseTo_ID <= 0)//less than or equl
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "select Warehouse for movement");
				return;
			}*/
			
			
			//productList.clear();
			//productList=this.getProductListWithOutAttribute(m_locatorfrom_id);
			
			for (int i=0; i<m_selectionList.size() ; i++)
			{
			if (isSelectionSelected(m_selectionList.get(i)))						
			{	
				Vector prLine=(Vector)productList.get(i);
				BigDecimal availableQty=(BigDecimal)prLine.get(2);
				//WNumberEditor mov_Qty = (WNumberEditor)numberBox.get(i);
				//BigDecimal movemntqty=(BigDecimal)mov_Qty.getValue();
				
				/*
				if(movemntqty == null)
				{
					FDialog.error(m_WindowNo, form, "Error", "Please give the movement quantity");
					isEntered=false;// 29 July 09
					return;
				}
				
				if(availableQty.compareTo(movemntqty)<0)
				{					
					FDialog.info(m_WindowNo, form,"The product quantity is not available.");
					isEntered=false;
					return;
				}
				*/
				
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
					
					//WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
					//BigDecimal movementQty = (BigDecimal)movQty.getValue();
					/*
					if(movementQty == null)
					{
						FDialog.error(m_WindowNo, form, "Error", "Please give the movement quantity");
						isEntered=false;// 29 July 09
						return;
					}
					*/
					//TotalMovementQty=TotalMovementQty.add(movementQty);
					
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);

					TotalQty=Env.ZERO;
					TotalQty=m_AvlQty;
					
					String DocNo = (String)DocNoBox.get(i);
					

					/*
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
					
					*/


					givenMovementList_msg=givenMovementList_msg+"" +
							"<tr>" +
								"<td><font size=-2>"+productName+"["+product1.getValue()+"]"+"</font></td>" +
								"<td><font size=-2>"+m_AvlQty+"</font></td>" +
								//"<td><font size=-2>"+movementQty+"</font></td>" +
								"<td><font size=1>"+DocNo+"</font></td>" +
							    "</tr>";
								
								//12 Oct 09
								Vector v=new Vector();
								BigDecimal sumQty=Env.ZERO;
								//BigDecimal qty2=movementQty;
								if(moveMap.containsKey(""+M_Product_ID1))
								{
									v=(Vector)moveMap.get(""+M_Product_ID1);
									BigDecimal qty1=Env.ZERO;
									qty1=(BigDecimal)v.get(1);
									//sumQty=qty1.add(qty2);
									v.set(1,sumQty);
								}
								else
								{
									//sumQty=qty2;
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
		     /* 
		      givenMovementList_msg=givenMovementList_msg+"" +
		      		"<tr >" +
		      		"<td BGCOLOR='#87AFC7'><font size=-2>"+prodVal+"</font></td>" +
		      		"<td BGCOLOR='#FFFF00'><font size=-2>"+qty1+"</font></td>" +
					"</tr>" 
				;
		      qty3=qty3.add(qty1);
		      */
		    }
		    
		    

			/*
		    givenMovementList_msg=givenMovementList_msg+"</td></tr>" ;
			 givenMovementList_msg=givenMovementList_msg+"" +
		 		"<tr>" +
		 			"<td ><font size=-2>GrandTotal:</font></td>" +
		 			"<td colspan=3><font size=-1><center>Product:<b>"+qty3+"</center></b></font></td>" +
		 		"</tr>" +
		 		"";*/

			givenMovementList_msg=givenMovementList_msg+"</table>";
			givenMovementList_msg=givenMovementList_msg+"<table>";
			try {
				FDialog.ask(m_WindowNo, form,"",givenMovementList_msg, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								if(!isSave)
								{	
									move_IDlist.clear();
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
																
																for ( int l =0; l< move_IDlist.size(); l++) {
																	int doc_ID =(Integer)move_IDlist.get(l);																	
																	printReport(doc_ID, "MFG Receive Note");
																}
																move_IDlist.clear();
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
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);

				//WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
				//movQty.setReadWrite(selected);
				return;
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
			ListItem moveWarehouseFieldvalueListitem = moveWarehouseField.getSelectedItem();
			KeyNamePair moveOrgKeyNamePair = null;
			if (moveWarehouseFieldvalueListitem != null)
			{
				moveOrgKeyNamePair = (KeyNamePair)moveWarehouseFieldvalueListitem.getValue();
				moveWarehouseFieldvalue= moveOrgKeyNamePair.getKey();
			}
			if(moveWarehouseFieldvalue!=null)
			{
				M_WareHouseTo_ID = Integer.valueOf(moveWarehouseFieldvalue+"").intValue();
			}

			/*
			if(M_WareHouseTo_ID <= 0)//less than or equl
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "select warehouse for movement");
				return;
			}*/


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
			
			
			//productList=this.getProductListWithOutAttribute(m_locatorfrom_id);
			
			for (int i=0; i<m_selectionList.size() ; i++)
			{
			if (isSelectionSelected(m_selectionList.get(i)))						
			{	
				Vector prLine=(Vector)productList.get(i);
				BigDecimal availableQty=(BigDecimal)prLine.get(2);
				//WNumberEditor mov_Qty = (WNumberEditor)numberBox.get(i);
				//BigDecimal movementqty=(BigDecimal)mov_Qty.getValue();
				/*
				if(availableQty.compareTo(movementqty)<0)
				{					
					FDialog.info(m_WindowNo, form,"The product quantity is not available.");
					isEntered=false;
					return;
				}
				*/
			}
			
			}
	
			MMovementExt mMovement =null;
			boolean isMovementCreated=false;
			BigDecimal TotalQty=Env.ZERO;
			BigDecimal TotalMovementQty=Env.ZERO;
			String productName="";
			MProduct product1=null;
			//M_Movement_ID=0; // 01Sep 09
			//validations
			boolean is_save = true;
			boolean isAtLeastOneSelected=false;
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					isAtLeastOneSelected=true;
					 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
					 product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
					 productName=product1.getName();
					 
				
					//WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
					//BigDecimal movementQty=(BigDecimal)movQty.getValue();
					//TotalMovementQty=TotalMovementQty.add(movementQty);
					
	
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
	
					TotalQty=Env.ZERO;
				
					if(TotalQty.compareTo(m_AvlQty)==1)
					{
						FDialog.error(m_WindowNo, form, "Error", "(movement qty) must be less than avlQty .["+product1.getName()+"-"+product1.getValue()+""+"]");
						return;
					}
				}
			}		
			//if no row selected		
			if(!isAtLeastOneSelected)
			{
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				return;
			}
			//start saving
			try{
				trx = Trx.get(Trx.createTrxName(trxName), true);
				System.out.println("WIcecreamMovement.java=====trx.getTrxName()::"+trx.getTrxName());
				System.out.println("IsTransaction Active: "+trx.isActive());
		      	trx.start();
				System.out.println("IsTransaction Active: "+trx.isActive());
				
				if(trx.isActive())
			     {	
			     set_TrxName(trx.getTrxName());
			//	for all product lines
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					//insert product componenets
					//WNumberEditor movQty1 = (WNumberEditor)numberBox.get(i);
					//BigDecimal MovementQty=(BigDecimal)movQty1.getValue();
					int M_Product_ID = ((Integer)m_productList.get(i)).intValue();
					//int M_AttributeSetInstance_ID=0;
					String DocNo = (String)DocNoBox.get(i);
					
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
					
					String descriptn="";
					descriptn= (String)description.getValue();
					
					Vector prLine=(Vector)productList.get(i);
					int  m_movement_id=(Integer)prLine.get(6);
					
					
					//WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
					//BigDecimal movementQty=(BigDecimal)movQty.getValue();
					
					
					
					
					mMovement = new MMovementExt (Env.getCtx(), m_movement_id, get_TrxName());
					MMovementLine MvLines[] = mMovement.getLines(true);
					
					for(MMovementLine MvLine :  MvLines)
					{
						//if(m_AvlQty.compareTo(movementQty)==1)
						
						if(MvLine.getM_Product_ID() == M_Product_ID)
						{
							//MvLine.setMovementQty(movementQty);
							MvLine.setDescription(descriptn);
							if (!MvLine.save())
							{
								is_save = false;
							}
							else
							{
								isMovementCreated=true;
								//info=info+"[MovementRef:"+mMovement.getDocumentNo()+"] \n";
							}
						}
					}
					
					//start processes
					if(mMovement !=null && is_save == true)
					{	
						//01 Sep 09
						if(isMovementCreated && !mMovement.getDocStatus().equals("CO"))
						{	
							System.out.println("run process 1 start");
							String status = mMovement.completeIt();
							
								if(status  == "CO")
								{
									mMovement.setDocStatus(status);
									mMovement.save();
									System.out.println("run process 1 end\n\n\n\n\n\n======================================");
									isSave=true;
									is_save = true;
									info=info+"[MovementRef:"+mMovement.getDocumentNo()+"] \n";
									
									move_IDlist.add(mMovement.get_ID());
								}
								else
								{
									isSave=false;
									is_save = false;
								}
							
						}
						if(mMovement.getDocStatus().equals("CO"))
						{
							//info="Error :Movement Not Saved";
							isSave=true;
							is_save = true;
						}
					}
					System.out.println("WMarketingMaterialReceive.java=====before commite 11");
					// before commit....checking....
					
					//int C_DocType_ID=0;
					/*
					if(TotalMovementQty.compareTo(Env.ZERO)==1 && !isMovementCreated)
					{	
						mMovement = new MMovement (Env.getCtx(), 0, get_TrxName());
						//description="Icecream Product Movement-"+now;
						mMovement.setDescription(descriptn);
						C_DocType_ID=1000022;//Material Movement
						mMovement.setMovementDate(DateTrx);
						mMovement.setC_DocType_ID(C_DocType_ID);
						mMovement.setApprovalAmt(Env.ZERO);
						mMovement.setAD_Org_ID(AD_Org_ID);
						boolean isSavemMovement=mMovement.save();
						if(!isSavemMovement)
						{
							System.out.println("Movement not saved");
						}
						else
						{
							//01 Sep 09
							M_Movement_ID=mMovement.get_ID();
						}
						info=info+"[MovementRef:"+mMovement.getDocumentNo()+"] \n";
						isMovementCreated=true;
					} */
					
					//WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
					//BigDecimal movementQty=(BigDecimal)movQty.getValue();
					/* 
					attributeset=this.product_AttributeIns_ID(M_Product_ID);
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
						m_locatorFrom_id=(Integer)attribute_set.get(0);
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
							
					getLocatorTo(M_WareHouseTo_ID);
					System.out.println(locatorTo_ID);
					String mMovemenDocumentNo="";
					if(mMovement !=null)
					{
						mMovemenDocumentNo=mMovement.getDocumentNo();
					}
					
					MMovementLine mMovementLine=null;
					if(MovementQty.compareTo(Env.ZERO)==1)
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
						boolean isSavemMovementLine=mMovementLine.save();
						if(!isSavemMovementLine)
						{
							System.out.println("MovementLine not saved");
						}
					}
					int mMovementLine_LineNo=0;
					if(mMovementLine !=null)
					{
						mMovementLine_LineNo=mMovementLine.getLine();
					}
					}*/
					}	//	line selected
			}	//	for all bom lines
	
			//start processes
			/*
			if(mMovement !=null && is_save == true)
			{	
				//01 Sep 09
				if(isMovementCreated)
				{	
					System.out.println("run process 1 start");
					String status = mMovement.completeIt();
					mMovement.setDocStatus(status);
					mMovement.save();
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
			System.out.println("WMarketingMaterialReceive.java=====before commite 11");*/
			// before commit....checking....
			if(is_save == true)
			 {
				trx.commit();
			    isSave = true;
			    System.out.println("WIcecreamMovement.java=====commited 11");
			    //String in="<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
				//isSave = true;
				//boolean ask1=FDialog.ask(m_WindowNo, form, in);
				//if(ask1)
				//{	
					//printReport(odr.getDocumentNo());
				//}
			    m_M_Movement_ID=0;
			 }
			else
			{
				System.out.println("Icecream Product Movement is not saved ");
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

	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		System.out.println("name::"+name);
		//if (value == null)
		//{
			//AD_Org_ID=0;
		//}
		//else
		//{	
			if(((String)name).equals("AD_Org_ID"))
			{
				if(value == null) {
					AD_Org_ID=0;
					wareHouseField.removeAllItems();
					locatorField.removeAllItems();
					movementDocField.removeAllItems();
					dispose();
					ad_warehouseFrom_id=0;
					m_M_Movement_ID=0;
					
				}else {
				
				if(value !="")
				{	
					AD_Org_ID=Integer.parseInt((""+value));
					KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
					wareHouseField.removeAllItems();
					locatorField.removeAllItems();
					movementDocField.removeAllItems();
					dispose();
					ad_warehouseFrom_id=0;
					m_M_Movement_ID=0;
					for (int i = 0; i < keyNamePair.length; i++)
					{
						wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
						//moveWarehouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
					
				}
				else
				{
					AD_Org_ID=0;
					wareHouseField.removeAllItems();
					locatorField.removeAllItems();
					movementDocField.removeAllItems();
					dispose();
					ad_warehouseFrom_id=0;
					m_M_Movement_ID=0;
				}
				}
				createMainPanel();
				enableOK();
			}
		//}
		if(((String)name).equals("productAmt"))
		{
			
			if (value == null)
			{
				return;
			}
			
			for(int i=0;i<m_selectionList.size();i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))						
				{	
					Vector prLine=(Vector)productList.get(i);
					BigDecimal availableQty=(BigDecimal)prLine.get(2);
					WNumberEditor mov_Qty = (WNumberEditor)numberBox.get(i);
					BigDecimal movemntqty=(BigDecimal)mov_Qty.getValue();
					if(movemntqty == null)
					{
						continue;
					}
					if(movemntqty.compareTo(availableQty)==1 || movemntqty.compareTo(Env.ZERO) == -1)
					{
						FDialog.info(m_WindowNo, form,"The product quantity is not available.");
						mov_Qty.setValue(null);
						isEntered=false;
						return;
						
					}
					BigDecimal LeftQty = availableQty.subtract(movemntqty);
					//leftQty = 
					WNumberEditor pp=(WNumberEditor)LeftQtyBox.get(i);
					pp.setValue(LeftQty);
					//LeftQtyBox.set(i, LeftQty);
					
				}
				
			}
			
		}
		
		/*
		KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.removeAllItems();
		//locatorField.removeAllItems();
		dispose();
		for (int i = 0; i < keyNamePair.length; i++)
		{
			wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}*/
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
				" AND l.m_warehouse_id=" +loginWarHouse +
				" and asi.M_AttributeSetInstance_ID!=0"+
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
	
	private void getLocatorTo(int warehouse_id)
	{
		String sql = "" +"select m_locator_id from m_locator where m_warehouse_id="+warehouse_id;
		System.out.println(sql);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				locatorTo_ID=rs.getInt(1);
			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}	
	}
	
	//=================by ayesha
	public KeyNamePair[] getMoveDocList(int m_locatorfrom_id)
	{
		String  sql = " select Distinct mv.m_movement_id "
				+ "  , case  \n"
				+ " 	when mvl.t_requisitionline_id > 0 then \n"
				+ " 		( select mv.documentno||'_'|| mp2.name ||'_'||mp.batchdocumentno\n"
				+ " 			from T_Requisition m \n"
				+ " 			join m_productionbatch mp on(mp.m_productionbatch_id = m.m_productionbatch_id)\n"
				+ "			join m_product mp2 on(mp2.m_product_id = mp.m_product_id)\n"
				+ "			where m.t_requisition_id  = (select t_requisition_id from t_requisitionline where t_requisitionline_ID = mvl.t_requisitionline_id )\n"
				+ "		)\n"
				+ " 	else\n"
				+ " 		mv.documentno end as doc_no "+
				//+ " ,mv.documentno as doc_no "+
					" from m_movementline mvl" +
					" join m_movement  mv on (mv.m_movement_id = mvl.m_movement_id)" +
					" join m_product  p on (p.m_product_id = mvl.m_product_id)" +
					" join m_movement  mv1 on (mv1.documentno = mv.poreference)" +
					" join m_movementline  mvl1 on (mvl1.m_movement_id = mv1.m_movement_id)" +
					" join m_locator  loc on (loc.m_locator_id = mvl1.m_locator_id)" +
					" join m_locator  loc1 on (loc1.m_locator_id = mvl.m_locatorto_id)" +
					" join m_warehouse  wh on (wh.m_warehouse_id = loc.m_warehouse_id)" +
					" where mvl.m_locatorto_id = "+m_locatorfrom_id+" and mv.docstatus = 'DR'" +
					" order by doc_no " ;
		
		System.out.println("getMoveDocList sql.toString()$$$$$$$$$$$$::"+sql.toString());
		
		return DB.getKeyNamePairs( sql, true);
	}
	public ArrayList getProductListofMovement(int m_locatorfrom_id, int sent_M_Movement_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");

		sql = new StringBuffer("");
		/*sql.append(
		"SELECT"+ 
		" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
		" s.M_Locator_ID, "+// 4
		" sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0)) AS QtyAvailable" + //5  19 Nov 09
		" FROM M_Storage s"+
		" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
		" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
		"join m_product_category cc  ON (cc.m_product_category_ID=p.m_product_category_ID)"+
		" WHERE " +
		"s.AD_Org_ID="+AD_Org_ID+" AND l.m_warehouse_id="+ M_Warehouse_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
		 " and cc.m_product_category_id in (  select m_product_category_id "+
		"from m_product_category where m_product_category_parent_id in " +
		"( select m_product_category_id from m_product_category  where  name like 'Ice cream FG BOX'  ) )"+		
		 " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID" +
		 " HAVING sum (s.QtyOnHand-s.QtyReserved) > 0" +
		 " order by p.Value" +
		 "");*/
		sql.append("" +
			" select Distinct p.m_product_id,p.Value,p.Name,mvl.movementqty,wh.name as from_loc" +
			" ,loc1.value as to_loc,mv.documentno as doc_no,mv1.documentno as linked_doc" +
			" ,mv.m_movement_id,cast(mv.movementdate as date) as movementdate" +
			" ,mvl.m_movementline_id, "+
			" DENSE_RANK() OVER (ORDER BY  mvl.m_movementline_id) AS sl "+
			" from m_movementline mvl" +
			" join m_movement  mv on (mv.m_movement_id = mvl.m_movement_id)" +
			" join m_product  p on (p.m_product_id = mvl.m_product_id)" +
			" join m_movement  mv1 on (mv1.documentno = mv.poreference)" +
			" join m_movementline  mvl1 on (mvl1.m_movement_id = mv1.m_movement_id)" +
			" join m_locator  loc on (loc.m_locator_id = mvl1.m_locator_id)" +
			" join m_locator  loc1 on (loc1.m_locator_id = mvl.m_locatorto_id)" +
			" join m_warehouse  wh on (wh.m_warehouse_id = loc.m_warehouse_id)" +
			" where mvl.m_locatorto_id = "+m_locatorfrom_id+" and mv.docstatus = 'DR'"
			+ " and mv.m_movement_id  = " +sent_M_Movement_ID+
			" order by mv.documentno,mvl.m_movementline_id "+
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
					line.add(rs.getBigDecimal(4));      //  3-Qty available    		//================line2[available qty]
					line.add(rs.getString(5));          //  from location
					line.add(rs.getString(7));			//doc_no
					line.add(rs.getString(8));			//linked_doc
					line.add(rs.getInt(9));				//m_movement_id
					line.add(rs.getDate(10));
					line.add(rs.getInt(12));
					line.add(rs.getInt(11));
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
	
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;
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
	
}