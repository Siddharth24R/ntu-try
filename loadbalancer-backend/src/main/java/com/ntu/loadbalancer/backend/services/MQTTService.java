package com.ntu.loadbalancer.backend.services;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * MQTT Service
 * Handles MQTT pub/sub for auto-scaling triggers
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Features:
 * - MQTT client connection
 * - Publish scaling events
 * - Subscribe to server status updates
 * - QoS 2 (exactly once delivery)
 */
@Service
@Slf4j
public class MQTTService {

    @Value("${mqtt.broker.url:tcp://localhost:1883}")
    private String brokerUrl;

    @Value("${mqtt.client.id:loadbalancer-backend}")
    private String clientId;

    @Value("${mqtt.topic.scaling:loadbalancer/scaling}")
    private String scalingTopic;

    @Value("${mqtt.topic.server-status:loadbalancer/server-status}")
    private String serverStatusTopic;

    @Value("${mqtt.enabled:false}")
    private boolean enabled;

    private MqttClient mqttClient;

    /**
     * Initialize MQTT connection
     */
    @PostConstruct
    public void connect() {
        if (!enabled) {
            log.info("MQTT service is disabled");
            return;
        }

        try {
            log.info("Connecting to MQTT broker: {}", brokerUrl);

            mqttClient = new MqttClient(brokerUrl, clientId);

            MqttConnectOptions options = new MqttConnectOptions();
            options.setCleanSession(true);
            options.setAutomaticReconnect(true);
            options.setConnectionTimeout(10);
            options.setKeepAliveInterval(20);

            mqttClient.connect(options);

            // Set callback for incoming messages
            mqttClient.setCallback(new MqttCallback() {
                @Override
                public void connectionLost(Throwable cause) {
                    log.warn("MQTT connection lost", cause);
                }

                @Override
                public void messageArrived(String topic, MqttMessage message) {
                    handleIncomingMessage(topic, new String(message.getPayload()));
                }

                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {
                    log.trace("MQTT message delivery complete");
                }
            });

            // Subscribe to server status updates
            mqttClient.subscribe(serverStatusTopic, 2);

            log.info("Connected to MQTT broker successfully");

        } catch (MqttException e) {
            log.error("Failed to connect to MQTT broker", e);
        }
    }

    /**
     * Publish scaling event to MQTT
     *
     * @param action "SCALE_UP" or "SCALE_DOWN"
     * @param reason Reason for scaling
     */
    public void publishScalingEvent(String action, String reason) {
        if (!enabled || mqttClient == null || !mqttClient.isConnected()) {
            log.debug("MQTT not available, skipping scaling event publish");
            return;
        }

        try {
            String payload = String.format("{\"action\":\"%s\",\"reason\":\"%s\",\"timestamp\":\"%s\"}",
                    action, reason, System.currentTimeMillis());

            MqttMessage message = new MqttMessage(payload.getBytes());
            message.setQos(2); // Exactly once delivery
            message.setRetained(false);

            mqttClient.publish(scalingTopic, message);

            log.info("Published scaling event: {} - {}", action, reason);

        } catch (MqttException e) {
            log.error("Failed to publish scaling event", e);
        }
    }

    /**
     * Publish server health status
     *
     * @param serverId Server ID
     * @param status Server status (HEALTHY, UNHEALTHY)
     * @param load Current load percentage
     */
    public void publishServerStatus(Integer serverId, String status, Double load) {
        if (!enabled || mqttClient == null || !mqttClient.isConnected()) {
            return;
        }

        try {
            String payload = String.format("{\"serverId\":%d,\"status\":\"%s\",\"load\":%.2f,\"timestamp\":%d}",
                    serverId, status, load, System.currentTimeMillis());

            MqttMessage message = new MqttMessage(payload.getBytes());
            message.setQos(1); // At least once delivery
            message.setRetained(true); // Retain last status

            mqttClient.publish(serverStatusTopic, message);

            log.debug("Published server status: Server {} - {} ({}%)", serverId, status, load);

        } catch (MqttException e) {
            log.error("Failed to publish server status", e);
        }
    }

    /**
     * Handle incoming MQTT messages
     *
     * @param topic Message topic
     * @param payload Message payload
     */
    private void handleIncomingMessage(String topic, String payload) {
        log.debug("Received MQTT message on topic {}: {}", topic, payload);

        // Process based on topic
        if (topic.equals(serverStatusTopic)) {
            log.info("Server status update: {}", payload);
            // Could trigger additional actions here
        }
    }

    /**
     * Disconnect from MQTT broker
     */
    @PreDestroy
    public void disconnect() {
        if (mqttClient != null && mqttClient.isConnected()) {
            try {
                log.info("Disconnecting from MQTT broker");
                mqttClient.disconnect();
                mqttClient.close();
            } catch (MqttException e) {
                log.error("Error disconnecting from MQTT broker", e);
            }
        }
    }

    /**
     * Check if MQTT is connected
     */
    public boolean isConnected() {
        return enabled && mqttClient != null && mqttClient.isConnected();
    }
}
