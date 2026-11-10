function AiReply({ text }) {
  if (!text) return null;

  return (
    <section className="ai-reply">
      <h2>Receptförslag</h2>
      <p>{text}</p>
    </section>
  );
}

export default AiReply;
