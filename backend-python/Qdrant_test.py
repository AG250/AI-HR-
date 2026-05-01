from qdrant_client import QdrantClient
from qdrant_client.http.models import Filter, FieldCondition, MatchValue
import os
import dotenv
dotenv.load_dotenv()
url = os.getenv("QDRANT_URL")
api_key = os.getenv("QDRANT_API_KEY")

client = QdrantClient(
    url=url,
    api_key=api_key,
)

result = client.scroll(
    collection_name="langchain_knowledge_base",
    scroll_filter=Filter(
        must=[
            FieldCondition(
                key="metadata.rag_namespace",
                match=MatchValue(value="interview")
            )
        ]
    ),
    limit=5,
    with_payload=True
)
if result:
    points, _ = result
else:
    points = []
    print("No results found")
for p in points:
    print("==== payload ====")
    print(p.payload)
    print("type:", type(p.payload.get("metadata.rag_namespace")))