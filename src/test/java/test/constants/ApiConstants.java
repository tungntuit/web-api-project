package test.constants;

public class ApiConstants {

    // ── HTTP status flags (Flat column in CSV) ────────────────────────────────
    public static final String SUCCESS                    = "Success";
    public static final String UNAUTHORIZE                = "Unauthorize";
    public static final String NO_AUTHORIZE               = "No Authorize";
    public static final String BAD_REQUEST                = "Bad request";
    public static final String NOT_FOUND_URL              = "Not found url";
    public static final String CONFLICT                   = "Conflict";
    public static final String DUPLICATE_TRANSMISSION     = "Duplicate Transmission";
    public static final String DUPLICATE_TRANSACTION      = "Duplicate Transaction";
    public static final String NOT_RUN                    = "Not run";
    public static final String SKIP                       = "Skip";

    // ── Response code flags ───────────────────────────────────────────────────
    public static final String AUTHORIZE                  = "Authorize";
    public static final String INVAID_INPUT               = "Invalid input";
    public static final String INVAID_FORMAT              = "Invalid format";
    public static final String EMPTY                      = "Empty";
    public static final String EXISTS                     = "Exists";
    public static final String NOT_FOUND                  = "Not found";
    public static final String NOT_FOUND_SOURCE           = "Not found source";
    public static final String INVALID_INFORMATION        = "Invalid information";
    public static final String INVALID_FUNCTION           = "Invalid function";
    public static final String TRANSACTION_IN_PROGRESS    = "Transaction in progress";
    public static final String REQUEST_IN_PROGRESS        = "Request in progress";
    public static final String NOT_ALLOWED                = "Not allowed";
    public static final String ERROR_T24                  = "Error T24";
    public static final String DO_NOT_HONOR               = "Do not honor";
    public static final String ERROR                      = "Error";
    public static final String INVALID_ACCOUNTNO          = "Invalid accountNo";
    public static final String USER_NOT_FOUND             = "User not found";
    public static final String OVERDRAFT                  = "OVERDRAFT";
    public static final String CURRENCY_MISSING           = "Currency missing";
    public static final String NO_RECORD                  = "No record";
    public static final String INVAID_PMTMETHOD           = "Invalid PmtMethod";
    public static final String OTP_REQUIRE                = "OTP Require";
    public static final String OTP_INVALID                = "OTP Invalid";
    public static final String CUSTOMER_DOESNT_EXIST      = "Customer doesnt exists";
    public static final String CUSTOMER_ALREADY_EXISTS    = "Customer already exists";
    public static final String TOO_MANY_CHARACTERS        = "Too many characters";
    public static final String FALSE                      = "False";
    public static final String TRUE                       = "True";
    public static final String OTP_NOT_VERIFIED           = "OTP not verified";
    public static final String SYSTEM_FAILURE             = "System failure";
    public static final String NAPAS_ERROR                = "Napas Error";
    public static final String INVALID_CURRENCY           = "Invalid currency";
    public static final String INVALID_CHANNEL            = "Invalid channel";
    public static final String DESCRIPTION_IN_BLACKLIST   = "Desciption in blacklist";
    public static final String BENEFICIARY_IN_BLACKLIST   = "Beneficiary in blacklist";
    public static final String TRANSFER_LIMIT_EXCEED      = "Transfer limit exceed";
    public static final String INVALID_TRANSACTION_AMOUNT = "Invalid transaction amount";
}
