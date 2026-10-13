package com.onebingwa.app.kubelet.application.ports.outbound

/**
 * Local Android ability to perform cluster capability work.
 * Cluster flags say what the group wants; this says what the phone can do.
 */
interface NodeCapabilityPort {
    /** CALL_PHONE + READ_PHONE_STATE and the USSD accessibility service. */
    fun canRunUssd(): Boolean

    /** SEND_SMS granted. */
    fun canSendMessages(): Boolean
}
