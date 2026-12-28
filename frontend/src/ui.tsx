export const Status = ({ loading, error, empty }: any) =>
  loading ? <p>Loading...</p> : error ? <p className="error">{error}</p> : empty ? <p>Nothing found.</p> : null;

export const Pager = ({ page, total, onPage }: any) => (
  <p>
    <button disabled={page <= 0} onClick={() => onPage(page - 1)}>Previous</button>
    {' '}Page {page + 1} of {Math.max(total, 1)}{' '}
    <button disabled={page + 1 >= total} onClick={() => onPage(page + 1)}>Next</button>
  </p>
);

export const values = (e: any) => { e.preventDefault(); return Object.fromEntries(new FormData(e.target)) as any; };
