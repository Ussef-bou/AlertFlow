package com.alertflow.dispatch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "dispatch")
public class DispatchProperties {

    private Topics topics = new Topics();
    private Consumer consumer = new Consumer();
    private Channels channels = new Channels();

    public Topics getTopics() {
        return topics;
    }

    public void setTopics(Topics topics) {
        this.topics = topics;
    }

    public Consumer getConsumer() {
        return consumer;
    }

    public void setConsumer(Consumer consumer) {
        this.consumer = consumer;
    }

    public Channels getChannels() {
        return channels;
    }

    public void setChannels(Channels channels) {
        this.channels = channels;
    }

    public static class Topics {

        private String input;
        private String output;

        public String getInput() {
            return input;
        }

        public void setInput(String input) {
            this.input = input;
        }

        public String getOutput() {
            return output;
        }

        public void setOutput(String output) {
            this.output = output;
        }
    }

    public static class Consumer {

        private String groupId;

        public String getGroupId() {
            return groupId;
        }

        public void setGroupId(String groupId) {
            this.groupId = groupId;
        }
    }

    public static class Channels {

        private Channel websocket = new Channel();
        private Channel email = new Channel();
        private Channel whatsapp = new Channel();

        public Channel getWebsocket() {
            return websocket;
        }

        public void setWebsocket(Channel websocket) {
            this.websocket = websocket;
        }

        public Channel getEmail() {
            return email;
        }

        public void setEmail(Channel email) {
            this.email = email;
        }

        public Channel getWhatsapp() {
            return whatsapp;
        }

        public void setWhatsapp(Channel whatsapp) {
            this.whatsapp = whatsapp;
        }
    }

    public static class Channel {

        private boolean enabled;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
}