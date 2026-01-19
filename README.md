# Vector Search Demo

A Spring Boot application demonstrating semantic search capabilities using vector embeddings with MongoDB Atlas Vector Search and ONNX Runtime.

## Overview

This project implements a semantic search system that converts text into vector embeddings using the `all-MiniLM-L6-v2` model and performs similarity searches in MongoDB Atlas. The application supports metadata filtering and provides RESTful APIs for document insertion and semantic search.

## Features

- **Text Embedding Generation**: Converts text to 384-dimensional vectors using ONNX Runtime
- **Semantic Search**: Performs vector similarity search with configurable similarity thresholds
- **Metadata Filtering**: Filter search results by domain and category
- **MongoDB Atlas Integration**: Uses MongoDB Atlas Vector Search for efficient vector operations
- **RESTful APIs**: Clean REST endpoints for document management and search

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.5**
- **MongoDB Atlas** (with Vector Search)
- **ONNX Runtime 1.17.1** (for ML model inference)
- **HuggingFace Tokenizers** (for text preprocessing)
- **Lombok** (for boilerplate code reduction)

## Project Structure

```
src/main/java/com/example/vector_search_demo/
├── config/
│   └── MongoConfig.java              # MongoDB configuration
├── controller/
│   ├── SemanticSearchController.java # Search API endpoints
│   └── TextDocumentController.java   # Document management endpoints
├── dto/
│   ├── SearchResultDto.java          # Search response model
│   ├── SemanticSearchRequest.java    # Search request model
│   └── TextInsertRequest.java        # Document insert request model
├── entity/
│   └── TextDocument.java             # MongoDB document entity
├── service/
│   ├── EmbeddingService.java         # Vector embedding generation
│   ├── RealTokenizer.java            # Text tokenization
│   ├── SemanticSearchService.java    # Search logic implementation
│   └── TextDocumentService.java      # Document CRUD operations
└── VectorSearchDemoApplication.java  # Main application class

src/main/resources/
├── models/
│   ├── all-MiniLM-L6-v2.onnx        # Pre-trained embedding model
│   ├── tokenizer.json               # Tokenizer configuration
│   └── vocab.txt                    # Vocabulary file
└── application.properties           # Application configuration
```

## Prerequisites

1. **Java 17** or higher
2. **Maven 3.6+**
3. **MongoDB Atlas** account with Vector Search enabled
4. **Internet connection** (for MongoDB Atlas)

## Setup Instructions

### 1. Clone the Repository
```bash
git clone <repository-url>
cd vector-search-demo
```

### 2. Configure MongoDB Atlas

Update `src/main/resources/application.properties`:
```properties
spring.data.mongodb.uri=mongodb+srv://<username>:<password>@<cluster>.mongodb.net/?appName=<cluster-name>
spring.data.mongodb.database=vectordb_demo
```

### 3. Create Vector Search Index

In MongoDB Atlas, create a vector search index named `embedding_index` on the `documents` collection:

```json
{
  "fields": [
    {
      "type": "vector",
      "path": "embedding",
      "numDimensions": 384,
      "similarity": "cosine"
    }
  ]
}
```

### 4. Build and Run

```bash
# Build the project
mvn clean compile

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### 1. Insert Document
**POST** `/api/documents`

Insert a new text document with automatic embedding generation.

**Request Body:**
```json
{
  "text": "Spring Boot is a Java framework for building web applications",
  "domain": "tech",
  "category": "spring"
}
```

**Response:**
```json
{
  "id": "507f1f77bcf86cd799439011",
  "text": "Spring Boot is a Java framework for building web applications",
  "embedding": [0.1234, -0.5678, ...], // 384-dimensional vector
  "domain": "tech",
  "category": "spring"
}
```

### 2. Semantic Search
**POST** `/api/search`

Perform semantic search with optional metadata filtering.

**Request Body:**
```json
{
  "query": "Java web development framework",
  "topK": 5,
  "domain": "tech",     // optional
  "category": "spring"  // optional
}
```

**Response:**
```json
[
  {
    "id": "507f1f77bcf86cd799439011",
    "text": "Spring Boot is a Java framework for building web applications",
    "score": 0.95
  },
  {
    "id": "507f1f77bcf86cd799439012",
    "text": "Java Spring framework simplifies enterprise application development",
    "score": 0.87
  }
]
```

## Key Components

### EmbeddingService
- Loads the `all-MiniLM-L6-v2` ONNX model
- Converts text to 384-dimensional vectors using mean pooling
- Handles tokenization and model inference

### SemanticSearchService
- Performs MongoDB Atlas Vector Search queries
- Applies metadata filters (domain, category)
- Implements similarity threshold filtering (≥0.80)
- Returns ranked search results

### TextDocumentService
- Manages document CRUD operations
- Automatically generates embeddings for new documents
- Integrates with MongoDB for persistence

## Configuration

### Application Properties
```properties
# Application name
spring.application.name=vector-search-demo

# MongoDB Atlas connection
spring.data.mongodb.uri=mongodb+srv://...
spring.data.mongodb.database=vectordb_demo

# Server configuration
server.port=8080
```

### Embedding Model
- **Model**: `all-MiniLM-L6-v2` (384 dimensions)
- **Similarity**: Cosine similarity
- **Threshold**: 0.80 (configurable in SemanticSearchService)

## Usage Examples

### 1. Insert Technology Documents
```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Content-Type: application/json" \
  -d '{
    "text": "MongoDB is a NoSQL database that stores data in flexible documents",
    "domain": "tech",
    "category": "database"
  }'
```

### 2. Search for Similar Content
```bash
curl -X POST http://localhost:8080/api/search \
  -H "Content-Type: application/json" \
  -d '{
    "query": "document database storage",
    "topK": 3,
    "domain": "tech"
  }'
```

## Performance Considerations

- **Vector Dimensions**: 384 (optimized for semantic similarity)
- **Search Candidates**: 10x topK for better recall
- **Similarity Threshold**: 0.80 (filters low-quality matches)
- **Model Size**: ~90MB ONNX model loaded in memory

## Troubleshooting

### Common Issues

1. **MongoDB Connection Failed**
   - Verify MongoDB Atlas URI and credentials
   - Check network connectivity and IP whitelist

2. **ONNX Model Loading Error**
   - Ensure model files are in `src/main/resources/models/`
   - Verify ONNX Runtime dependency is included

3. **Vector Search Index Missing**
   - Create the `embedding_index` in MongoDB Atlas
   - Ensure index configuration matches 384 dimensions

### Logs
Check application logs for detailed error messages:
```bash
mvn spring-boot:run
```

## Development

### Adding New Features
1. **Custom Embeddings**: Modify `EmbeddingService` for different models
2. **Additional Filters**: Extend metadata fields in `TextDocument`
3. **Search Algorithms**: Customize similarity calculations in `SemanticSearchService`

### Testing
```bash
# Run tests
mvn test

# Run with specific profile
mvn spring-boot:run -Dspring.profiles.active=dev
```

## License

This project is for demonstration purposes. Please ensure compliance with model licenses and MongoDB Atlas terms of service.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

---

**Note**: This is a demo application. For production use, consider implementing proper error handling, security measures, and performance optimizations.