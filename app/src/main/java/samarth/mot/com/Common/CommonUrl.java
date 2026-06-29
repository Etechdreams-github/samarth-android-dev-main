package samarth.mot.com.Common;

/**
 * Created by Admin on 2/6/2017.
 */

public class CommonUrl {


//    public static String MAIN_URL = "http://35.154.38.47/samarth/api2/"; //Global
//    public static String IMAGE_URL = "http://35.154.38.47/samarth/"; //Global
    //public static String MAIN_URL = "http://192.168.1.169/ISDS/trunk/code/api/"; //Global

    /* public static String MAIN_URL = "http://35.154.38.47/samarth/Api/"; //Global
    public static String IMAGE_URL = "http://35.154.38.47/samarth/";
    public static String CANDIDATE_REGISTRATION = "http://35.154.38.47/samarth/CandidateApi/"; //Global
    public static String GRIVANCE = "http://35.154.38.47/samarth/GrievanceApi/registration"; //Global
    public static String GET_CATOEGRY = "http://35.154.38.47/samarth/GrievanceApi/"; //Global
    public static String GET_GRIVANCE_LIST = "http://35.154.38.47/samarth/GrievanceApi/response"; //Global*/



    public static String MAIN_URL = "https://samarth-textiles.gov.in/Api/"; //Global
    //public static String MAIN_URL = "http://103.195.218.115/Api/"; //Global (Public IP)
    //public static String MAIN_URL = "http://10.192.215.101/Api/"; //Global (Private IP)
    public static String IMAGE_URL = "https://samarth-textiles.gov.in/"; //Global
    public static String BASE_URL = "https://samarth-textiles.gov.in/";
    //public static String IMAGE_URL = "http://103.195.218.115/"; //Global
    public static String CANDIDATE_REGISTRATION = "https://samarth-textiles.gov.in/CandidateApi/"; //Global
    public static String GRIVANCE = "https://samarth-textiles.gov.in/GrievanceApi/registration"; //Global
    public static String GET_CATOEGRY = "https://samarth-textiles.gov.in/GrievanceApi/"; //Global
    public static String GET_GRIVANCE_LIST = "https://samarth-textiles.gov.in/GrievanceApi/response"; //Global
    public static String BATCH_URL = "https://samarth-textiles.gov.in/BatchApi/"; //Global
    public static String GRIEVANCE_MAIN_URL = "https://samarth-textiles.gov.in/PublicGrevianceApi/";

    public static String Web_login = MAIN_URL + "login";
    public static String STATE = MAIN_URL + "getState";
    public static String GETSECTOR = MAIN_URL + "getSectors";
    public static String GETCOURSE = MAIN_URL + "getCourses";
    public static String DISTRICT = MAIN_URL + "getDistrict";
    public static String TRAINING_CENTER_SAVE = MAIN_URL + "addBasic";
    public static String SECTOR = MAIN_URL + "getSectors";
    public static String COURSE = MAIN_URL + "getCourses";
    public static String GET_COURSE_COURSE = MAIN_URL + "getcourse";
    public static String GET_COURSE_COURSE_List_DELETE = MAIN_URL + "deleteSelectCourses/";
    public static String TRAINING_INFRASTRUCTURE_LIST = MAIN_URL + "allTrainingCenter";
    public static String VIEW_TRAINING_CENTER_Detail = MAIN_URL + "TrainingCenterListById";
    public static String VIEW_TRAINING_INFRASTRUCTURE_Detail = MAIN_URL + "InfraStructure";
    public static String VIEW_HUMAN_RESOURCES_List = MAIN_URL + "HumanResourcesList";
    public static String VIEW_Course_Detail = MAIN_URL + "ListOfCourseDetails";
    public static String CLASS_ROOM_LIST = MAIN_URL + "addVerificationRemarksByClassroom";
    public static String LAB_ROOM_LIST = MAIN_URL + "addVerificationRemarksByLab";
    public static String VIEW_HUMAN_RESOURCES_Detail = MAIN_URL + "HumanResourcesDatabyId";
    public static String SUBMIT_RECOMMONDED = MAIN_URL + "addReccomdation";
    public static String TRAINING_IA_LIST = MAIN_URL + "ListOfIa";
    public static String UPLOAD_IMAGE = MAIN_URL + "ImageUploadTrainingCenter";
    public static String REMARKS = MAIN_URL + "addDecisionRemarksv2";
    public static String GET_RECOMMONDED = MAIN_URL + "getReccomdation";
    public static String VERIFICATION = MAIN_URL + "addVerificationRemarks";
    public static String SUBMIT_MACHINE = MAIN_URL + "addVerificationRemarksByMachine";
    public static String RECOMMENDATION_REMARKS = MAIN_URL + "AddRecomendationByCourse";
    public static String GETRRECOMAI = MAIN_URL + "capacityCalculatorList";
    public static String GETROOMIMAGES = MAIN_URL + "GetroomsImage";
    public static String ROOMS_IMAGE_UPLOAD = MAIN_URL + "roomsImageUpload";
    public static String ADDFINALREPORTS = MAIN_URL + "AddRecomendationByTc";
    public static String ADDTCNOTFOUNDFINALREPORTS = MAIN_URL + "tcNotFound";
    public static String GETFINALREPORTS = MAIN_URL + "GetRecomendationByTc";
    public static String GETTCNOTFOUNDFINALREPORTS = MAIN_URL + "GetRecomendationByTc";
    public static String CLASSROOM_LIST = MAIN_URL + "ListOfCourseDetailsClass";
    public static String LAB_LIST = MAIN_URL + "ListOfCourseDetailsLab";
    public static String LAB_MACHINE_LIST = MAIN_URL + "ListOfCourseDetailsLab";
    public static String CHANGE_PASSWORD = MAIN_URL + "changePassword";

    public static String FORGOT_PASSWORD = MAIN_URL + "forgotPassword";
    public static String VERIFICATION_INFRA = MAIN_URL + "addVerificationRemarksInfra";
    public static String MACHINE = MAIN_URL + "GetMachineName";
    public static String LAB_IMAGE_UPLOAD = MAIN_URL + "machineImageUpload";
    public static String GET_IMAGE = MAIN_URL + "machineImage";
    public static String DELETE_IMAGE = MAIN_URL + "deleteMachineImage";
    public static String DELETE_ClLASSROOM_IMAGE = MAIN_URL + "deleteRoomImage";
    public static String DELETE_INFRA_IMAGE = MAIN_URL + "deleteInfraImage";
    public static String UPDATE_TRAINING_CENTER_BYID = MAIN_URL + "updatetrainingcenterlistbyid";
    public static String ADD_ROOM = MAIN_URL + "addRooms";
    public static String ADD_LAB_ROOM = MAIN_URL + "addRooms";


    public static String IP_LOGIN = BATCH_URL + "login";
    public static String CHANGE_IP_PASSWORD = BATCH_URL + "changePassword";
    public static String BATCH_LIST = BATCH_URL + "getBatchDetail";
    public static String BATCH_DATE_LIST = BATCH_URL + "getBatchDetailById";
    public static String BATCH_DATE_IMAGES = BATCH_URL + "getImageDetailByDate";
    public static String BATCH_DATE_IMAGE_UPLOAD = BATCH_URL + "addBatchDetailByDate";

    public static String GET_STATES = GRIEVANCE_MAIN_URL + "getState";
    public static String GET_IPS = GRIEVANCE_MAIN_URL + "getIplist";
    public static String GET_TCS = GRIEVANCE_MAIN_URL + "getTclist";
    public static String GET_COURSES = GRIEVANCE_MAIN_URL + "getCourse";
    public static String SAVE_GRIEVANCE = GRIEVANCE_MAIN_URL + "saveGrievance";

    public static String LIVE_IP__LIST = BASE_URL + "Pve_tc_allocation/get_tc_details_by_pve";
    public static String LIVE_PHYSICAL_VERIFICATION_SUBMIT = BASE_URL + "Pve_tc_allocation/save_batch_audit_details";
    public static String LIVE_PHYSICAL_VERIFICATION_MACHINE_LIST = BASE_URL + "Pve_tc_allocation/get_machine_list";


}
