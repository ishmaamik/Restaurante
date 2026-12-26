export const Loading = () => <div className="loading" aria-label="Loading"><span /></div>;

export const PageHeader = ({ eyebrow, title, children }) => (
  <header className="page-header">
    <div>
      <p className="eyebrow">{eyebrow}</p>
      <h1>{title}</h1>
    </div>
    <div>{children}</div>
  </header>
);

export const Empty = ({ title, children }) => (
  <div className="empty">
    <h3>{title}</h3>
    {children}
  </div>
);

export const ErrorNote = ({ message }) =>
  message ? <p className="error-note" role="alert">{message}</p> : null;
