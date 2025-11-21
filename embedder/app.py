from fastapi import FastAPI
from pydantic import BaseModel
from sentence_transformers import SentenceTransformer
from transformers import pipeline
from langdetect import detect
import hashlib

app = FastAPI()

embed_model = SentenceTransformer("all-MiniLM-L6-v2")
sentiment_model = pipeline("sentiment-analysis")

class Input(BaseModel):
    title: str
    text: str

@app.post("/analyze")
def analyze(data: Input):
    text = f"{data.title}\n\n{data.text}"

    try:
        lang = detect(text)
    except:
        lang = "unknown"

    embedding = embed_model.encode(text).tolist()

    sentiment_raw = sentiment_model(text[:500])[0]
    sentiment_score = sentiment_raw["score"] if sentiment_raw["label"] == "POSITIVE" else -sentiment_raw["score"]

    # simple extractive summary
    sentences = text.split(".")
    summary = ". ".join(sentences[:2]).strip() + "."

    unique_key = hashlib.sha256(text.encode()).hexdigest()

    return {
        "embedding": embedding,
        "sentiment": sentiment_score,
        "summary": summary,
        "language": lang,
        "unique_key": unique_key
    }
