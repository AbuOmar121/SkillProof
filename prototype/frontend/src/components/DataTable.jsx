/**
 * A table that turns into one card per row when its own space is narrow (see components.css).
 * The roles are explicit because some browsers drop table semantics once the display is changed.
 *
 * columns: [{ title, cell: (row) => content }]; variant adds a class for a different card layout.
 */
export default function DataTable({ columns, rows, rowKey, variant }) {
  return (
    <div className="table-wrap">
      <table className={variant ? `data ${variant}` : 'data'} role="table">
        <thead role="rowgroup">
          <tr role="row">{columns.map((c) => <th key={c.title} role="columnheader" scope="col">{c.title}</th>)}</tr>
        </thead>
        <tbody role="rowgroup">
          {rows.map((row, i) => (
            <tr key={rowKey ? rowKey(row) : i} role="row">
              {columns.map((c) => {
                const content = c.cell(row);
                return (
                  <td key={c.title} role="cell" data-label={c.title}>
                    {content !== false && content != null && <div>{content}</div>}
                  </td>
                );
              })}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
