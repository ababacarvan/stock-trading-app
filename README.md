Stock Trading App — Plateforme de Trading avec Agents IA
Microservices Spring Boot 4 + Spring AI + Python LangChain + MCP (Model Context Protocol)



Vue d'ensemble
Stock Trading App est une plateforme de trading boursier simulée, construite selon une architecture microservices moderne. Elle permet aux utilisateurs de gérer un portefeuille, passer des ordres d'achat/vente, suivre les prix en temps réel, et interagir avec un agent IA conversationnel capable d'exécuter des actions concrètes sur la plateforme via le protocole MCP (Model Context Protocol).

Le projet démontre une maîtrise complète de l'écosystème Spring Boot 4 / Spring AI 2.1, couplée à une couche Python pour l'orchestration d'agents LLM, le tout relié par un API Gateway sécurisé et un service discovery Eureka.
------------------------------------------------------------------------------------------------------
🏗 Architecture
text
┌─────────────────────────────────────────────────────────────────────┐
│                        CLIENT (Web / Mobile)                        │
└─────────────────────────────────────────────────────────────────────┘
│
▼
┌─────────────────────────────────────────────────────────────────────┐
│                    API GATEWAY (Spring Cloud)                       │
│         • JWT Authentication  • Routage dynamique Eureka            │
│         • Injection X-User-Id  • CORS                               │
└─────────────────────────────────────────────────────────────────────┘
│
┌─────────────┬───────────┼───────────┬─────────────┐
▼             ▼           ▼           ▼             ▼
┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐
│  User    │ │  Order   │ │  Market  │ │Portfolio │ │   AI     │
│ Service  │ │ Service  │ │  Data    │ │ Service  │ │ Services │
│  :8081   │ │  :8082   │ │  :8083   │ │  :8084   │ │  :8085   │
└──────────┘ └──────────┘ └──────────┘ └──────────┘ │  :8089   │
│            │           │           │        └──────────┘
└────────────┴─────┬─────┴───────────┘              │
▼                                │
┌────────────────────────┐                    │
│  Kafka (Event Bus)     │                    │
│  • user.registered     │                    │
│  • order.executed      │                    │
│  • stock.price.updated │                    │
└────────────────────────┘                    │
│                                │
▼                                ▼
┌────────────────────────┐      ┌──────────────────────┐
│  Redis (Cache)         │      │   MCP Protocol       │
│  • Prix temps réel     │      │  (Streamable HTTP)   │
└────────────────────────┘      └──────────────────────┘




--------------------------------------------------------------------------------------------------------------
🛠 Stack technique

Catégorie	Technologies
Backend Java	Spring Boot 4.2, Spring AI 2.1, Spring Cloud 2026.0
Langage	Java 21 (Records, Virtual Threads, Pattern Matching)
Service Discovery	Netflix Eureka
API Gateway	Spring Cloud Gateway (réactif)
Messagerie	Apache Kafka
Cache	Redis
Bases de données	H2 (dev) / extensible PostgreSQL
Sécurité	JWT (JJWT 0.12.6), Spring Security Crypto
IA Java	Spring AI (OpenAI-compatible, MCP Client/Server)
IA Python	FastAPI, LangChain, Pydantic, python-dotenv, LangGraph, Uvicorn, LangChain-MCP-Adapters, Groq (GPT-OSS-120B)
Frontend temps réel	WebSocket (STOMP)
Build	Maven, Python venv
🧩 Microservices
1. user-service — Port 8081
   Gestion des utilisateurs, authentification et portefeuille.

Inscription / connexion avec JWT (access + refresh tokens)

Génération automatique d'un portefeuille (10 000 € par défaut)

Opérations wallet : addFunds, deductFunds, creditFunds

Publication d'événement Kafka user.registered

Exposition MCP : outils pour l'agent IA (getUserById, addFunds, etc.)

2. order-service — Port 8082
   Passage et exécution d'ordres boursiers.

Ordres BUY / SELL avec vérification du solde et du prix courant

Appels Feign vers user-service (débit/crédit) et market-data-service (prix)

Publication d'événements order.executed / order.failed

Exposition MCP : outil placeOrder pour l'agent IA

3. market-data-service — Port 8083
   Simulation de marché en temps réel.

Prix mis à jour toutes les 2 secondes (mouvement aléatoire ±0.5%)

Cache Redis pour lecture basse latence

Diffusion WebSocket /topic/prices/{symbol}

Publication Kafka stock.price.updated

Exposition MCP : getCurrentPrice, getAllPrices

4. portfolio-service — Port 8084
   Calcul du portefeuille et des performances.

Agrégation des holdings par utilisateur

Calcul P&L (Profit & Loss) en temps réel : valeur actuelle vs investie

Pourcentage de gain/perte par position et global

Exposition MCP : getPortfolio pour l'agent IA

5. api-gateway — Port 8088
   Point d'entrée unique et sécurisé.

GlobalFilter JWT : validation du token, injection X-User-Id

Routage dynamique via Eureka (DiscoveryClientRouteDefinitionLocator)

Endpoints publics : /login, /register, /ws, /actuator/health

Suppression des headers d'identité fournis par le client (anti-spoofing)

6. ai-agentic — Port 8089 (Spring AI)
   Agent IA natif Spring AI utilisant le MCP Client.

Connexion aux 4 serveurs MCP via Streamable HTTP

Chat client OpenAI-compatible (Groq openai/gpt-oss-120b)

Endpoint REST /ai/chat?query=...

Découverte automatique des outils exposés par les microservices

7. ai-service — Port 8085 (Python)
   Agent IA alternatif en Python pour orchestration avancée.

FastAPI + LangChain + LangChain-MCP-Adapters

MultiServerMCPClient pour connexion simultanée aux 4 serveurs MCP

Agent create_tool_calling_agent avec raisonnement multi-étapes

API REST /ai/chat (POST JSON)

🔄 Communication inter-services
Synchrone — OpenFeign + Eureka
text
order-service ──Feign──▶ user-service     (débit/crédit wallet)
order-service ──Feign──▶ market-service   (prix courant)
portfolio-service ─Feign─▶ market-service (valorisation)
Asynchrone — Kafka
Topic	Producteur	Consommateur(s)
user.registered	user-service	(notifications, analytics)
order.executed	order-service	portfolio-service
order.failed	order-service	(monitoring)
stock.price.updated	market-service	(streaming, alertes)
Temps réel — WebSocket
text
market-service ──STOMP──▶ /topic/prices/{symbol} ──▶ Clients frontend
🤖 Intelligence Artificielle
Le projet implémente deux agents IA complémentaires exploitant le Model Context Protocol (MCP) — standard ouvert permettant à un LLM de découvrir et d'appeler dynamiquement des outils exposés par des services distants.

Architecture MCP
text
┌──────────────────┐         ┌─────────────────────────────┐
│   ai-service     │◀──MCP──▶│  user-server     :8081/mcp  │
│   (Python)       │         │  order-server    :8082/mcp  │
│   FastAPI        │         │  market-server   :8083/mcp  │
│   LangChain      │         │  portfolio-server:8084/mcp  │
└──────────────────┘         └─────────────────────────────┘
┌──────────────────┐                    ▲
│   ai-agentic     │◀──────MCP──────────┘
│   (Spring AI)    │
└──────────────────┘
Capacités de l'agent
L'utilisateur peut demander en langage naturel :

"Quel est le prix actuel d'AAPL ? Achète-moi 10 actions si mon solde le permet."

L'agent va alors :

Appeler getCurrentPrice("AAPL") via MCP

Appeler getUserById(userId) pour vérifier le solde

Calculer si le solde est suffisant

Appeler placeOrder(userId, "AAPL", 10, "BUY") si oui

Retourner une réponse contextualisée

Pourquoi deux implémentations ?
Critère	ai-agentic (Spring AI)	ai-service (Python)
Langage	Java 21	Python 3.11+
Framework	Spring AI 2.1	LangChain
Avantage	Intégration native Spring, cohérence stack	Écosystème IA plus riche, prototypage rapide
Cas d'usage	Agent embarqué dans l'écosystème Java	Agent avancé, expérimentation, RAG
Cette double implémentation démontre la polyvalence technique et la capacité à faire cohabiter deux écosystèmes (JVM + Python) autour d'un standard commun (MCP).

🔒 Sécurité
JWT signé (HS256) avec access token (15 min) et refresh token (7 jours)

Validation centralisée au niveau de l'API Gateway

Injection du X-User-Id par le gateway uniquement (les headers client sont supprimés)

Hachage des mots de passe via BCryptPasswordEncoder

Endpoints sensibles protégés par défaut (whitelist explicite)

Isolation des secrets via variables d'environnement (GROQ_API_KEY, BASE_URL_AI)

🚀 Démarrage rapide
Prérequis
Java 21

Maven 3.9+

Python 3.11+

Docker (pour Kafka, Redis, Eureka)

Clé API Groq

1. Infrastructure
   bash
   docker-compose up -d   # Kafka, Redis
2. Microservices Spring Boot
   bash
# Dans l'ordre
mvn spring-boot:run -pl eureka-server
mvn spring-boot:run -pl user-service
mvn spring-boot:run -pl market-data-service
mvn spring-boot:run -pl order-service
mvn spring-boot:run -pl portfolio-service
mvn spring-boot:run -pl api-gateway
mvn spring-boot:run -pl ai-agentic
3. Service IA Python
   bash
   cd ai-service
   python -m venv venv
   source venv/bin/activate         # Windows: .\venv\Scripts\activate
   pip install -r requirements.txt

echo "GROQ_API_KEY=ta_cle_ici" > .env
uvicorn main:app --host 0.0.0.0 --port 8085



Compétences démontrées
Ce projet met en évidence une expertise sur :

✅ Architecture microservices (Spring Cloud, Eureka, Gateway)

✅ Spring Boot 4 / Java 21 (Records, Virtual Threads)

✅ Spring AI & MCP (Client/Server, Streamable HTTP, Tool Calling)

✅ Intelligence Artificielle appliquée (LangChain, agents, LLM)

✅ Messagerie événementielle (Kafka, topics, producers/consumers)

✅ Cache distribué (Redis)

✅ Sécurité applicative (JWT, filtres réactifs, bonnes pratiques)

✅ Communication synchrone (OpenFeign, Load Balancing)

✅ Communication temps réel (WebSocket STOMP)

✅ Interopérabilité Java ↔ Python via protocole standard

✅ API-First Design (contrats REST, DTOs, validation)