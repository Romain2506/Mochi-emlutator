package com.mochi.emulator.input

import android.content.Context
import android.hardware.input.InputManager
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import com.mochi.emulator.emulatorapi.ControllerInput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.shareIn
import kotlinx.coroutines.flow.SharingStarted
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InputManager @Inject constructor(
    private val context: Context
) : LifecycleObserver {

    private val inputManager = context.getSystemService(Context.INPUT_SERVICE) as InputManager
    private val connectedControllers = MutableStateFlow<List<ControllerInfo>>(emptyList())
    val controllers: Flow<List<ControllerInfo>> = connectedControllers

    private val controllerListeners = mutableListOf<ControllerListener>()
    private val keyListeners = mutableListOf<KeyListener>()
    private val touchListeners = mutableListOf<TouchListener>()
    private val motionListeners = mutableListOf<MotionListener>()

    private var isListening = false

    data class ControllerInfo(
        val deviceId: Int,
        val name: String,
        val vendorId: Int,
        val productId: Int,
        val isGamepad: Boolean,
        val hasAnalogSticks: Boolean,
        val hasTriggers: Boolean,
        val hasTouchpad: Boolean,
        val hasMotion: Boolean,
        val hasBattery: Boolean,
        val batteryLevel: Int = -1,
        val isConnected: Boolean = true,
    )

    interface ControllerListener {
        fun onControllerConnected(controller: ControllerInfo)
        fun onControllerDisconnected(deviceId: Int)
        fun onControllerChanged(controller: ControllerInfo)
    }

    interface KeyListener {
        fun onKeyDown(deviceId: Int, keyCode: Int, event: KeyEvent): Boolean
        fun onKeyUp(deviceId: Int, keyCode: Int, event: KeyEvent): Boolean
    }

    interface TouchListener {
        fun onTouch(deviceId: Int, event: MotionEvent): Boolean
    }

    interface MotionListener {
        fun onMotion(deviceId: Int, event: MotionEvent): Boolean
    }

    fun addControllerListener(listener: ControllerListener) {
        controllerListeners.add(listener)
    }

    fun removeControllerListener(listener: ControllerListener) {
        controllerListeners.remove(listener)
    }

    fun addKeyListener(listener: KeyListener) {
        keyListeners.add(listener)
    }

    fun removeKeyListener(listener: KeyListener) {
        keyListeners.remove(listener)
    }

    fun addTouchListener(listener: TouchListener) {
        touchListeners.add(listener)
    }

    fun removeTouchListener(listener: TouchListener) {
        touchListeners.remove(listener)
    }

    fun addMotionListener(listener: MotionListener) {
        motionListeners.add(listener)
    }

    fun removeMotionListener(listener: MotionListener) {
        motionListeners.remove(listener)
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    fun startListening() {
        if (isListening) return
        isListening = true
        scanControllers()
        inputManager.registerInputDeviceListener(controllerListener, null)
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
    fun stopListening() {
        if (!isListening) return
        isListening = false
        inputManager.unregisterInputDeviceListener(controllerListener)
    }

    private val controllerListener = object : InputManager.InputDeviceListener {
        override fun onInputDeviceAdded(deviceId: Int) {
            scanControllers()
        }

        override fun onInputDeviceRemoved(deviceId: Int) {
            val controller = connectedControllers.value.find { it.deviceId == deviceId }
            controller?.let {
                connectedControllers.value = connectedControllers.value.filter { it.deviceId != deviceId }
                controllerListeners.forEach { it.onControllerDisconnected(deviceId) }
            }
        }

        override fun onInputDeviceChanged(deviceId: Int) {
            scanControllers()
        }
    }

    private fun scanControllers() {
        val deviceIds = inputManager.getInputDeviceIds()
        val controllers = mutableListOf<ControllerInfo>()

        for (deviceId in deviceIds) {
            val device = inputManager.getInputDevice(deviceId)
            if (device != null && isGameController(device)) {
                controllers.add(createControllerInfo(device))
            }
        }

        val oldControllers = connectedControllers.value
        connectedControllers.value = controllers

        // Notify listeners of changes
        for (controller in controllers) {
            val old = oldControllers.find { it.deviceId == controller.deviceId }
            if (old == null) {
                controllerListeners.forEach { it.onControllerConnected(controller) }
            } else if (old != controller) {
                controllerListeners.forEach { it.onControllerChanged(controller) }
            }
        }

        for (old in oldControllers) {
            if (!controllers.any { it.deviceId == old.deviceId }) {
                controllerListeners.forEach { it.onControllerDisconnected(old.deviceId) }
            }
        }
    }

    private fun isGameController(device: InputDevice): Boolean {
        val sources = device.sources
        return (sources and InputDevice.SOURCE_GAMEPAD) != 0 ||
               (sources and InputDevice.SOURCE_JOYSTICK) != 0 ||
               (sources and InputDevice.SOURCE_DPAD) != 0
    }

    private fun createControllerInfo(device: InputDevice): ControllerInfo {
        val hasAnalogSticks = device.getMotionRange(MotionEvent.AXIS_X) != null &&
                             device.getMotionRange(MotionEvent.AXIS_Y) != null &&
                             device.getMotionRange(MotionEvent.AXIS_Z) != null &&
                             device.getMotionRange(MotionEvent.AXIS_RZ) != null

        val hasTriggers = device.getMotionRange(MotionEvent.AXIS_LTRIGGER) != null &&
                         device.getMotionRange(MotionEvent.AXIS_RTRIGGER) != null

        val hasTouchpad = device.getMotionRange(MotionEvent.AXIS_TOUCH_MAJOR) != null

        val hasMotion = device.getMotionRange(MotionEvent.AXIS_GENERIC_1) != null ||
                       device.getMotionRange(MotionEvent.AXIS_GENERIC_2) != null ||
                       device.getMotionRange(MotionEvent.AXIS_GENERIC_3) != null

        val hasBattery = device.batteryState != null
        val batteryLevel = device.batteryState?.batteryLevel?.toInt() ?: -1

        return ControllerInfo(
            deviceId = device.id,
            name = device.name,
            vendorId = device.vendorId,
            productId = device.productId,
            isGamepad = (device.sources and InputDevice.SOURCE_GAMEPAD) != 0,
            hasAnalogSticks = hasAnalogSticks,
            hasTriggers = hasTriggers,
            hasTouchpad = hasTouchpad,
            hasMotion = hasMotion,
            hasBattery = hasBattery,
            batteryLevel = batteryLevel,
        )
    }

    fun onKeyDown(deviceId: Int, keyCode: Int, event: KeyEvent): Boolean {
        for (listener in keyListeners) {
            if (listener.onKeyDown(deviceId, keyCode, event)) return true
        }
        return false
    }

    fun onKeyUp(deviceId: Int, keyCode: Int, event: KeyEvent): Boolean {
        for (listener in keyListeners) {
            if (listener.onKeyUp(deviceId, keyCode, event)) return true
        }
        return false
    }

    fun onTouch(deviceId: Int, event: MotionEvent): Boolean {
        for (listener in touchListeners) {
            if (listener.onTouch(deviceId, event)) return true
        }
        return false
    }

    fun onMotion(deviceId: Int, event: MotionEvent): Boolean {
        for (listener in motionListeners) {
            if (listener.onMotion(deviceId, event)) return true
        }
        return false
    }

    fun getController(deviceId: Int): ControllerInfo? {
        return connectedControllers.value.find { it.deviceId == deviceId }
    }

    fun getDefaultController(): ControllerInfo? {
        return connectedControllers.value.firstOrNull { it.isGamepad }
    }

    fun createControllerInput(
        deviceId: Int,
        buttonStates: Map<Int, Boolean>,
        axisStates: Map<Int, Float>
    ): ControllerInput {
        val buttons = buttonStates.entries.fold(0) { acc, entry ->
            if (entry.value) acc or (1 shl entry.key) else acc
        }

        val leftX = axisStates[MotionEvent.AXIS_X] ?: 0f
        val leftY = axisStates[MotionEvent.AXIS_Y] ?: 0f
        val rightX = axisStates[MotionEvent.AXIS_Z] ?: 0f
        val rightY = axisStates[MotionEvent.AXIS_RZ] ?: 0f
        val leftTrigger = axisStates[MotionEvent.AXIS_LTRIGGER] ?: 0f
        val rightTrigger = axisStates[MotionEvent.AXIS_RTRIGGER] ?: 0f

        return ControllerInput(
            buttons = buttons,
            analogStickLeft = leftX to leftY,
            analogStickRight = rightX to rightY,
            triggerLeft = leftTrigger,
            triggerRight = rightTrigger,
        )
    }

    // Button mapping constants
    companion object {
        const val BUTTON_A = 96   // KEYCODE_BUTTON_A
        const val BUTTON_B = 97   // KEYCODE_BUTTON_B
        const val BUTTON_X = 99   // KEYCODE_BUTTON_X
        const val BUTTON_Y = 100  // KEYCODE_BUTTON_Y
        const val BUTTON_L1 = 102 // KEYCODE_BUTTON_L1
        const val BUTTON_R1 = 103 // KEYCODE_BUTTON_R1
        const val BUTTON_L2 = 104 // KEYCODE_BUTTON_L2
        const val BUTTON_R2 = 105 // KEYCODE_BUTTON_R2
        const val BUTTON_SELECT = 109 // KEYCODE_BUTTON_SELECT
        const val BUTTON_START = 108  // KEYCODE_BUTTON_START
        const val BUTTON_THUMBL = 106 // KEYCODE_BUTTON_THUMBL
        const val BUTTON_THUMBR = 107 // KEYCODE_BUTTON_THUMBR
        const val BUTTON_DPAD_UP = 19
        const val BUTTON_DPAD_DOWN = 20
        const val BUTTON_DPAD_LEFT = 21
        const val BUTTON_DPAD_RIGHT = 22
        const val BUTTON_MODE = 110 // KEYCODE_BUTTON_MODE
    }
}

data class ButtonMapping(
    val action: String,
    val keyCode: Int,
    val isAxis: Boolean = false,
    val axisIndex: Int = -1,
    val axisThreshold: Float = 0.5f,
    val isInverted: Boolean = false,
)

data class ControllerProfile(
    val name: String,
    val consoleType: String,
    val mappings: List<ButtonMapping>,
    val deadZone: Float = 0.15f,
    val triggerDeadZone: Float = 0.1f,
    val vibrationEnabled: Boolean = true,
    val vibrationStrength: Float = 1.0f,
)