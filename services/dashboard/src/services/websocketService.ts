import { Client, IMessage } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import type { AlertDetails } from "../types/alert";
import { api } from "./api";

type AlertListener = (alert: AlertDetails) => void;

let client: Client | null = null;
const listeners = new Set<AlertListener>();

function getClient(): Client {
  if (client) return client;

  client = new Client({
    webSocketFactory: () => new SockJS(`${api.BASE_URL}/ws`),
    reconnectDelay: 5000,
    onConnect: () => {
      client!.subscribe("/topic/alerts", (message: IMessage) => {
        try {
          const alert: AlertDetails = JSON.parse(message.body);
          listeners.forEach((listener) => listener(alert));
        } catch (e) {
          console.error("Could not parse real-time alert payload", e);
        }
      });
    }
  });

  client.activate();
  return client;
}

export const websocketService = {
  subscribe(listener: AlertListener): () => void {
    getClient();
    listeners.add(listener);
    return () => listeners.delete(listener);
  }
};
