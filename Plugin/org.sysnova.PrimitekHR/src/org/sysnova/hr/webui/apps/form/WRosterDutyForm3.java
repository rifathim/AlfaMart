package org.sysnova.hr.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.Combobox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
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
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
//import org.eevolution.model.X_T_HR_Roster;
//import org.sysnova.webui.factory.RosterDutyForm;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.general.model.GeneralQueryCode;
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.X_T_HR_Roster;
import org.zkoss.zk.ui.HtmlNativeComponent;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import java.util.Map;

import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;

/*
 * 
 * @version v 1.0.0 2016/07/15 
 * @Author - Asif Anwar
 * Updated by shyamal 
 */
public class WRosterDutyForm3 extends CustomViewFormFactory
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	/** Product to create BOMs from */
	private MProduct m_product;

	/** BOM Qty */
	private BigDecimal m_qty = Env.ONE;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WRosterDutyForm3.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();

	/** List of all quantities */
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();

	/** List of all products */
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private VerticalBox selectionPanel = new VerticalBox();
	private Listbox productField = new Listbox();
	private Textbox productQty = new Textbox();

	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private Label deptLabel = new Label();
	private WTableDirEditor deptField;

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();

	Properties ctx = Env.getCtx();
	GridField m_gridField = null;

	private Label dateLabelFrom = new Label();
	private Label dateLabelTo = new Label();
	private WDateEditor dateFieldFrom = new WDateEditor();
	private WDateEditor dateFieldTo = new WDateEditor();

	Panel parameterPanel = new Panel();
	private int AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());
	private int HR_Department_ID = 0;
	private Timestamp dateFrom = null;
	private Timestamp dateTo = null;

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;
	Row productColRow = null;
	Panel productListPanel = new Panel();
	private String info = "";
	int M_Production_ID = 0;
	HashMap givenProductList_hm = new HashMap();
	int statusID = 0;
	boolean isSave = false;
	boolean isEntered = false;
	String versionNo = "v 1.4.1 2010/12/21";
	HashMap totalQtyMap = new HashMap();
	private Combobox shift = new Combobox();
	private String m_Shift = null;
	ArrayList data = new ArrayList();
	TreeMap<Integer, Vector> selections = new TreeMap<Integer, Vector>();
	TreeMap<Integer, Vector> productMap = new TreeMap<Integer, Vector>();
	private boolean m_selectionActive = true;
	int orgID = 0;

	Groupbox employeeDisplayGroupBox = new Groupbox();

	private Grid productgrid = new Grid();
	private Label SN = new Label();
	private Label PVALUE = new Label();
	private Label doclabel = new Label();
	private Label ODRQTY = new Label();
	private Label CNL = new Label();
	private Label empIDLabel = new Label();
	private Label empValueLabel = new Label();
	private Label empNameLabel = new Label();
	private Label dateFromLabel = new Label();
	private Label dateToLabel = new Label();

	private Label day1Label = new Label();
	private Label day2Label = new Label();
	private Label day3Label = new Label();
	private Label day4Label = new Label();
	private Label day5Label = new Label();
	private Label day6Label = new Label();
	private Label day7Label = new Label();

	Rows prows = productgrid.newRows();
	Row topRow = null;
	Panel allProductPanel = new Panel();

	ArrayList productList = new ArrayList();
	private Listbox shiftListBox = new Listbox();
	private Listbox shiftListBox2 = new Listbox();
	private Listbox shiftListBox3 = new Listbox();
	private Listbox shiftListBox4 = new Listbox();
	private Listbox shiftListBox5 = new Listbox();
	private Listbox shiftListBox6 = new Listbox();
	private Listbox shiftListBox7 = new Listbox();
	HashMap map = new HashMap();

	//
	HashMap empselectWiseMap = new HashMap();
	long totalDays = 0;
	KeyNamePair[] shiftkeyNamePair = null;
	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;
	//

	public WRosterDutyForm3() {
		log.info("");
		try {
			Env.setContext(Env.getCtx(), m_WindowNo, "", "");
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	/**
	 * Dispose
	 */
	public void dispose() {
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
	}

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */
	MLookup shiftL = null;
	GeneralQueryCode gq = null;

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		MLookup orgLookup = MLookupFactory.get(ctx, m_WindowNo, 0, 3660, DisplayType.TableDir);
		orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false, true);
		orgField.addValueChangeListener(this);

		String sqlColumnID = "select AD_Column_ID from ad_column where columnname='HR_Department_ID' and ad_table_id=(select ad_table_id from ad_table where tablename='HR_Department')";
		int AD_Column_ID = DB.getSQLValue(null, sqlColumnID);
		MLookup DeptLookup = MLookupFactory.get(ctx, m_WindowNo, 0, AD_Column_ID, DisplayType.TableDir);
		deptField = new WTableDirEditor(DeptLookup, "HR_Department_ID", "", false, false, true);
		deptField.addValueChangeListener(this);

		// Date set to Login Date
		dateLabelFrom.setText(Msg.getMsg(Env.getCtx(), "Date From"));
		dateLabelTo.setText(Msg.getMsg(Env.getCtx(), "Date To"));

		dateFieldFrom = new WDateEditor("dateFrom", true, false, true, null);
		dateFieldFrom.addValueChangeListener(this);

		dateFieldTo = new WDateEditor("dateTo", true, false, true, null);
		dateFieldTo.addValueChangeListener(this);

		for (int i = 0; i < orgLookup.getSize(); i++) {
			Object obj = orgLookup.getElementAt(i);
			if (obj instanceof KeyNamePair) {

				KeyNamePair lookupKNPair = (KeyNamePair) obj;
				int y = lookupKNPair.getKey();
				// AD_Org_ID=lookupKNPair.getKey();
			}
		}
		//
		gq = new GeneralQueryCode();
		int ColumnID = gq.getColumnID("T_HR_Shift", "T_HR_Shift_ID");
		shiftL = MLookupFactory.get(Env.getCtx(), m_WindowNo, ColumnID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "T_HR_Shift_ID", 0, false, "");

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 * 
	 * @param order
	 * @param invoice
	 * @param project
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		deptLabel.setValue("Department");

		Caption caption = new Caption("Location Selection");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		// org
		if (AD_Org_ID > 0) {
			/// getParameterArrayList = getEmployees();
			orgField.setReadWrite(false);
			orgField.setValue(AD_Org_ID);
			shiftkeyNamePair = getShifts();
		}

		row1 = rows.newRow();
		row1.appendCellChild(orgLabel, 1);
		orgLabel.setStyle("font-weight: bold;");
		row1.appendCellChild(orgField.getComponent(), 2);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");

		// dept
		row1.appendCellChild(deptLabel, 1);
		deptLabel.setStyle("font-weight: bold;");
		row1.appendCellChild(deptField.getComponent(), 2);
		ZKUpdateUtil.setWidth(deptField.getComponent(), "100%");

		// next row Date
		/// row1 = rows.newRow();
		Label t = new Label("Date Range");
		row1.appendCellChild(t, 1);
		t.setStyle("font-weight: bold;");
		Hbox hbox = new Hbox();
		hbox.appendChild(dateFieldFrom.getComponent());
		hbox.appendChild(dateFieldTo.getComponent());
		row1.appendCellChild(hbox, 2);

		confirmPanel.setEnabled("Ok", false);
	}

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */
	HtmlNativeComponent style = null;

	private void createMainPanel() {
		log.config(": " + m_product);
		System.out.println("...createmainpanel()...");
		form.getChildren().clear();
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		totalQtyMap.clear();
		givenProductList_hm.clear();

		getParameterArrayList.clear();

		grpSelectionPanel.setStyle("width:98%; left:0%; top:0%; background:#ccffff;overflow:auto;");
		form.appendChild(grpSelectionPanel);

		grpSelectProd.setStyle("height:70%; width:100%;  position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd);

		style = new HtmlNativeComponent("style");
		style.setPrologContent(
				".no-border-groupbox .z-groupbox-header, .no-border-groupbox .z-groupbox-content {width: 200% !important;}");
		grpSelectProd.setSclass("no-border-groupbox");
		form.appendChild(style);

		confirmPanel.setStyle("width:98%;position:absolute; left:0%;top:93%; overflow:auto");
		form.appendChild(confirmPanel);

		form.setBorder("normal");

		Caption title = new Caption("Select Employee");

		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);

		enableOK();
	}

	private void enableOK() {
		confirmPanel.setEnabled("Ok", true);
	}

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		Object orgFieldValue = orgField.getValue();
		if (orgFieldValue != null) {
			AD_Org_ID = Integer.valueOf(orgFieldValue + "").intValue();
			setOrgID(AD_Org_ID);
		}
		if (source instanceof Checkbox) {
			confirmPanel.setEnabled("Ok", true);
		}
		if (source == orgField) {
			Object orgFieldValue1 = orgField.getValue();
			if (orgFieldValue1 != null) {
				AD_Org_ID = Integer.valueOf(orgFieldValue1 + "").intValue();
				System.out.println("Org ID from onEvent : " + AD_Org_ID);
				setOrgID(AD_Org_ID);
			} else {
				System.out.println("Nothing.....");
			}
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isCheck();
		}
	}

	void isCheck() throws Exception {
		Boolean isEntered = false;
		for (int i = 0; i < m_selectionList.size(); i++) {

			if (isSelectionSelected(m_selectionList.get(i))) {
				isEntered = true;
			}
		}
		if (isEntered == false) {
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
			return;
		}
		//
		try {
			FDialog.ask(m_WindowNo, form, "", "Do u want to save?", new Callback<Boolean>() {

				@Override
				public void onCallback(Boolean result) {
					if (result) {
						try {
							cmd_save();
						} catch (Exception e) {
							return;
						}
					} else {
						return;
					}
				}
			});
		} catch (Exception e) {

		}
	}

	Trx trx = null;
	String trxName = "RosterDuty";

	private void cmd_save() throws Exception {

		try {
			boolean isCommit = true;

			trx = Trx.get(Trx.createTrxName(trxName), true);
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
				FDialog.info(m_WindowNo, form, info + "<br>" + "Data Not Save");
				return;
			}

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());

				int shiftID = 0;
				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {

						int HR_emp_ID = (Integer) allEmployeesArrayList.get(i);

						String RosterID = "";
						int record_ID = 0;

						if (empselectWiseMap.containsKey(HR_emp_ID)) {
							ArrayList selectedShiftPerDateList = (ArrayList) empselectWiseMap.get(HR_emp_ID);

							for (int k = 0; k < selectedShiftPerDateList.size(); k++) {
								Vector empEachShift = (Vector) selectedShiftPerDateList.get(k);
								RosterID = (String) empEachShift.get(0);
								Listbox pp = (Listbox) empEachShift.get(1);
								if (RosterID == null)
									RosterID = "";
								//
								day.setTime(dateFrom);
								day.add(Calendar.DATE, k);
								date = day.getTime();
								myDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
								String d = myDateFormat.format(date);
								Timestamp date = Timestamp.valueOf(d);
								String day = myDateFormat.format(date);
								//
								if (RosterID.isEmpty()) { // not exists any entry
									record_ID = 0;
									boolean isSave = entryOfRoster(record_ID, date, HR_emp_ID, pp, false, day);
									if (!isSave) {
										isCommit = false;
										info = info + "Roster is not saved !!";
									}
								} else if (RosterID.contains(",")) { // multi shift exists
									// delete existing & save
									record_ID = 0;
									boolean isSave = entryOfRoster(record_ID, date, HR_emp_ID, pp, true, day);
									if (!isSave) {
										isCommit = false;
										info = info + "Roster is not saved !!";
									}

								} else { // single shift exists previous (now can be multi or not )
									// multi selecteded or not
									int sCount = pp.getSelectedCount();
									int[] sindex = pp.getSelectedIndices();
									for (int m = 0; m < sindex.length; m++) {
										if (sindex[m] == 0) {
											sCount--;
											break;
										}
									}
									//
									if (sCount > 1) { // // existing record single shift , now multi selected
										// delete existing & save
										record_ID = 0;
										boolean isSave = entryOfRoster(record_ID, date, HR_emp_ID, pp, true, day);
										if (!isSave) {
											isCommit = false;
											info = info + "Roster is not saved !!";
										}
										//
									} else { // existing record single shift , also single shift selected
										record_ID = Integer.valueOf(RosterID);
										boolean isSave = entryOfRoster(record_ID, date, HR_emp_ID, pp, false, day);
										if (!isSave) {
											isCommit = false;
											info = info + "Roster is not saved !!";
										}
									}
								}
								//
							}
						}
					}
				}
				//
				if (isCommit == true) {
					trx.commit();
					FDialog.info(m_WindowNo, form, "info", "Record Saved Successfully");
					reloadData();
				} else {
					isSave = false;
					isCommit = false;
					info = info + "Error. Rolled Back ";
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
						FDialog.info(m_WindowNo, form, "info", info + e1.getMessage());
					}
					FDialog.info(m_WindowNo, form, "info", info);
				}
			} else { // Transaction is not active

				isCommit = false;
				info = info + "Error. Rolled Back ";

				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}
		} catch (Exception e) {
			info = "<font color=red>Error :Not Saved.Plese Give entry Again.</font>";
			isSave = false;
			System.out.println("Excep" + e.getMessage());
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("trx1 Rollback Excep" + e1.getMessage());
			}
			System.out.println("Transaction has rollbacked");
			FDialog.info(m_WindowNo, form, "info", info + e.getMessage());
		} finally {
			if (trx != null) {
				trx.close();
				set_TrxName(null);
			}
		}
	}

	private boolean entryOfRoster(int record_ID, Timestamp date, int HR_emp_ID, Listbox pp, boolean isDelete,
			String day) {

		if (isDelete) {
			String sql = "DELETE FROM  T_HR_Roster  Where hr_employee_id = " + HR_emp_ID + " And  date1::date = '" + day
					+ "'::date  ";
			int no = DB.executeUpdateEx(sql, get_TrxName());
			if (no <= 0) {
				info = info + "Roster not deleted. !!";
				return false;
			}
		}
		//
		int shiftID = 0;
		Set set = pp.getSelectedItems();
		Iterator iter = set.iterator();
		int x = 0;
		while (iter.hasNext()) {
			shiftID = 0;
			ListItem listitemProduct = (ListItem) iter.next();
			Object productFieldvalue = null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemProduct != null) {
				productFieldKeyNamePair = (KeyNamePair) listitemProduct.getValue();
				productFieldvalue = productFieldKeyNamePair.getKey();
				shiftID = Integer.valueOf(productFieldvalue + "").intValue();
				if (shiftID > 0) {
					{
						X_T_HR_Roster hrRoster = new X_T_HR_Roster(Env.getCtx(), record_ID, get_TrxName());
						if (record_ID == 0) {
							hrRoster.setDate1(date);
						}
						hrRoster.setHR_Employee_ID(HR_emp_ID);
						hrRoster.setT_HR_Shift_ID(shiftID);

						boolean isSave = hrRoster.save();
						if (!isSave)
							return isSave;
					}
				}
			}
		}
		return true;
	}

	private void reloadData() {
		showAllData();
	}

	/**
	 * Is Selection Selected
	 * 
	 * @param source CheckBox or RadioButton
	 * @return true if selected
	 */

	private boolean isSelectionSelected(Object source) {
		boolean retValue = false;

		if (source instanceof Checkbox)
			retValue = ((Checkbox) source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio) source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);

		return retValue;
	} // isSelected

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	int totCnt = 0;

	private void displayProduct() {

		grpSelectProd.getChildren().clear();

		if (prows != null)
			prows.getChildren().clear();
		if (topRow != null)
			topRow.getChildren().clear();

		if (productColRow1 != null) {
			productColRow1.getChildren().clear();
		}
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}

		allProductPanel.getChildren().clear();

		grpSelectProd.appendChild(allProductPanel);
		grpSelectProd.appendChild(HeaderPanel);
		allProductPanel.appendChild(productgrid);
		HeaderPanel.appendChild(entryPanelLayout);

		grpSelectProd.setStyle("height:65%;overflow-y: hidden;overflow-x: scroll;position:absolute;width:100%;");
		HeaderPanel.setStyle("height:10%; width:200%;position:absolute;");
		allProductPanel.setStyle("top:11%;height:81%; width:200%;overflow-y:scroll;position:absolute;");

		clearListData();
		employeeDisplayPanel();

		productList = getParameterArrayList;
		for (int i = 0; i < productList.size(); i++) {
			ArrayList productLine1 = (ArrayList) productList.get(i);
			employeeDisplay(productLine1);
		}

		if (totCnt > 16) {
			style.setPrologContent(
					".no-border-groupbox .z-groupbox-header, .no-border-groupbox .z-groupbox-content {width: 200% !important;}");
			grpSelectProd.setStyle("height:65%;overflow-y: hidden;overflow-x: scroll;position:absolute;width:100%;");
			HeaderPanel.setStyle("height:10%; width:200%;position:absolute;");
			allProductPanel.setStyle("top:11%;height:81%; width:200%;overflow-y:scroll;position:absolute;");

		} else {
			int no = 100; // 100/totCnt
			grpSelectProd.setStyle("height:65%;overflow-y: hidden;overflow-x: scroll;position:absolute;width:100%;");
			HeaderPanel.setStyle("height:10%; width:" + no + "%;position:absolute;");
			allProductPanel.setStyle("top:11%;height:81%; width:" + no + "%;overflow-y:scroll;position:absolute;");
			style.setPrologContent(
					".no-border-groupbox .z-groupbox-header, .no-border-groupbox .z-groupbox-content {width: 100% !important;}");
		}
	}

	private void clearListData() {
		allEmployeesArrayList.clear();
		empselectWiseMap.clear();
		m_selectionList.clear();
	}

	private void employeeDisplayPanel() {
		CNL.setValue("Select");

		empNameLabel.setValue("Employee Name");
		empValueLabel.setValue("Employee ID");

		productColRow1 = productRows1.newRow();

		productColRow1.appendCellChild(CNL, 1);
		CNL.setStyle("font-weight: bold;color:#666699");

		productColRow1.appendCellChild(empNameLabel, 1);
		empNameLabel.setStyle("font-weight: bold;color:#666699");

		productColRow1.appendCellChild(empValueLabel, 1);
		empValueLabel.setStyle("font-weight: bold;color:#666699");

		// show data by date range
		myDateFormat = new SimpleDateFormat("dd-MMM-yyyy");
		Timestamp currentDate = null;
		ArrayList dateLabelList = new ArrayList();
		dayString = "";

		for (int i = 0; i < totalDays; i++) {
			day.setTime(dateFrom);
			day.add(Calendar.DATE, i);
			currentDate = new Timestamp(day.getTimeInMillis());
			dayString = myDateFormat.format(currentDate);

			Label t = new Label(dayString);
			productColRow1.appendCellChild(t, 1);
			t.setStyle("font-weight: bold;color:#666699");
			dateLabelList.add(t);
		}
		//
	}

	ArrayList allRowsArrayList = new ArrayList();
	ArrayList allEmployeesArrayList = new ArrayList();
	int empSeq = -1;

	String rosterID = "";
	String shiftRec = "";
	String SelectedshiftRec = "";

	private void employeeDisplay(ArrayList productLine) {

		rosterID = "";
		shiftRec = "";
		SelectedshiftRec = "";

		topRow = prows.newRow();

		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		topRow.appendCellChild(cb, 1);

		int empID = (Integer) (productLine.get(0));
		MHREmployee emp = new MHREmployee(Env.getCtx(), empID, get_TrxName());
		String empName = String.valueOf(productLine.get(1));
		String empValue = String.valueOf(productLine.get(2));

		topRow.appendCellChild(new Label(empName), 1);

		topRow.appendCellChild(new Label(empValue), 1);

		Timestamp currentDate = null;
		myDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
		ArrayList listBoxSlctList = new ArrayList();
		totCnt = 0;

		empSeq = -1;

		for (int ii = 0; ii < totalDays; ii++) {

			day.setTime(dateFrom);
			day.add(Calendar.DATE, ii);
			date = day.getTime();
			String d = myDateFormat.format(date);
			//

			int[] selecteds = null;
			getexistingRosterID(empID, d);
			if (shiftRec != null)
				selecteds = new int[(shiftRec.split(",")).length];
			int sindex = 0;
			//
			Listbox shiftListBox = new Listbox();
			shiftListBox.setMold("select");
			shiftListBox.setRows(1);
			String tooltiptext = "press Ctrl and select Multiple Shift";
			shiftListBox.setTooltiptext(tooltiptext);
			//shiftListBox.setMultiple(true);
			// shiftListBox.setHeight("50px");
			topRow.appendCellChild(shiftListBox, 1);
			ZKUpdateUtil.setWidth(shiftListBox, "100%");
			for (int i = 0; i < shiftkeyNamePair.length; i++) {
				shiftListBox.appendItem(shiftkeyNamePair[i].getName(), shiftkeyNamePair[i]);

				if (shiftRec != null && shiftRec.contains("" + shiftkeyNamePair[i].getKey())) {
					selecteds[sindex] = i;
					sindex++;

					if (shiftkeyNamePair[i].getKey() > 0) {
						if (SelectedshiftRec.length() > 0) {
							SelectedshiftRec = SelectedshiftRec + ", " + shiftkeyNamePair[i].getName();
						} else {
							SelectedshiftRec = shiftkeyNamePair[i].getName();
						}
					}
				}

				if (emp.getT_HR_Shift_ID() > 0 && (emp.getT_HR_Shift_ID() == shiftkeyNamePair[i].getKey())) {
					empSeq = i;
					
					if (shiftRec != null && !shiftRec.isEmpty()) {
						SelectedshiftRec = shiftkeyNamePair[i].getName();
					}
				}
			}
			//
			if (shiftRec != null && !shiftRec.isEmpty()) {
				shiftListBox.setSelectedIndices(selecteds);
			} else {
				if (emp.getT_HR_Shift_ID() > 0)
					shiftListBox.setSelectedIndex(empSeq);
			}
			shiftListBox.setTooltiptext(tooltiptext+ "; "+SelectedshiftRec);
			
			
			Vector line = new Vector();
			line.add(rosterID);
			line.add(shiftListBox);
			listBoxSlctList.add(line);

			totCnt++;
		}
		empselectWiseMap.put(empID, listBoxSlctList); // all date selected
		allEmployeesArrayList.add(empID);
		//
	}

	private boolean isPeriodOpen() throws Exception {
		Timestamp DateTrx = (Timestamp) dateFieldFrom.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialProduction)) {
			return false;
		} else
			return true;
	}

	int M_Employee_ID = 0;
	String employeeValue = "";
	String employeeName = "";

	private ArrayList getEmployees() {
		ArrayList parameterArrayList = new ArrayList();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		String sql = " SELECT Distinct e.hr_employee_ID,e.Value as ID, e.name   FROM   hr_employee e "
				+ " WHERE e.isactive = 'Y'" + " And (e.AD_Org_ID= " + AD_Org_ID + ") ";
		if (HR_Department_ID > 0)
			sql += " AND e.hr_department_id= " + HR_Department_ID + " ";
		sql += "ORDER BY e.value";

		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				parametersList = new ArrayList();
				M_Employee_ID = rs.getInt(1);
				employeeValue = rs.getString(2);
				employeeName = rs.getString(3);
				System.out.println(M_Employee_ID + ", " + employeeValue + ", " + employeeName);
				parametersList.add(M_Employee_ID);
				parametersList.add(employeeName);
				parametersList.add(employeeValue);
				parameterArrayList.add(parametersList);
				System.out.println(parameterArrayList);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return parameterArrayList;
	}

	private KeyNamePair[] getShifts() {
		String sql = null;
		sql = " SELECT s.t_hr_shift_id, s.name as shift From t_hr_shift s"
				+ " join ad_org org on(s.ad_org_id=org.ad_org_id) " + " where s.ad_org_id=" + AD_Org_ID
				+ " Order By s.name ";
		/// if (HR_Department_ID>0)
		/// sql += " Where hr_department_id = "+HR_Department_ID+" ";
		/// sql += "Order By s.name ";
		return DB.getKeyNamePairs(sql, true);
	}

	private void getexistingRosterID(int empID, String day) {

		rosterID = "";
		shiftRec = "";

		String sql = null;
		day = day.substring(0, 10);
		sql = " SELECT string_agg(T_HR_Shift_id::varchar,','),string_agg(t_hr_roster_ID::varchar,',') "
				+ " From t_hr_roster Where hr_employee_id = " + empID + " And trunc(date1) = '" + day + "'  ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				rosterID = rs.getString(2);
				shiftRec = rs.getString(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	public ArrayList parametersList = new ArrayList();
	ArrayList getParameterArrayList = new ArrayList();
	ArrayList sevenDaysArrayList = new ArrayList();

	String dateFromString = "";
	String dateToString = "";

	Calendar day = Calendar.getInstance();
//	String dayString = null;
	Calendar day2 = Calendar.getInstance();
	String day2String = null;
	Calendar day3 = Calendar.getInstance();
	String day3String = null;
	Calendar day4 = Calendar.getInstance();
	String day4String = null;
	Calendar day5 = Calendar.getInstance();
	String day5String = null;
	Calendar day6 = Calendar.getInstance();
	String day6String = null;
	Calendar day7 = Calendar.getInstance();
	String day7String = null;

	String dayString = null;
	Date date = null;
	Date date2 = null;
	SimpleDateFormat myDateFormat = null;

	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();

		if (source == orgField) {
			AD_Org_ID = 0;
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
			}
			shiftkeyNamePair = getShifts();
		}

		if (source == deptField) {
			HR_Department_ID = 0;
			if (value != null) {
				HR_Department_ID = Integer.parseInt(("" + value));
			}
		}

		if (source == dateFieldTo) {
			if (value != null) {
				dateTo = (Timestamp) dateFieldTo.getValue();
			}

			long diffInMillies = Math.abs(dateTo.getTime() - dateFrom.getTime());
			long diff = TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS);
			totalDays = diff + 1;
		}

		if (source == dateFieldFrom) {
			if (value != null) {
				dateFrom = (Timestamp) dateFieldFrom.getValue();
			}
		}

		//
		showAllData();

	}

	private void showAllData() {
		createMainPanel();
		getParameterArrayList.clear();
		getParameterArrayList = getEmployees();
		if (getParameterArrayList != null && dateFrom != null && dateTo != null) {
			displayProduct();
		}

	}

	public int getOrgID() {
		return orgID;
	}

	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	/**
	 * Set Trx
	 * 
	 * @param trxName transaction
	 */
	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	} // setTrx

	/**
	 * Get Trx
	 * 
	 * @return transaction
	 */
	public String get_TrxName() {
		return m_trxName;
	} // getTrx

	public ADForm getForm() {
		return form;

	}
}
