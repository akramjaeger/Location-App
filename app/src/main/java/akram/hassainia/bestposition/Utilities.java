package akram.hassainia.bestposition;

public class Utilities {
    public static final String REQUEST_SMS="Envoyer moi votre position.";
    public static final String RESPONSE_SMS="Ma position est:";

    public static final String CHANNEL_ID="BestLocations_ID";

    public static String IP_SERVER="192.168.0.125";

    /**
     * emulateur : 10.0.2.2
     * local : IPv4
     * heberger : nom de domaine
     */

    public static final String URL_GETALLPOSITION="http://"+IP_SERVER+"/servicephp/getall.php";
    public static final String URL_ADDPOSITION="http://"+IP_SERVER+"/servicephp/addposition.php";
    public static final String URL_UPDATEPOSITION="http://"+IP_SERVER+"/servicephp/updateposition.php";
    public static final String URL_DELETEPOSITION="http://"+IP_SERVER+"/servicephp/deleteposition.php";
}
