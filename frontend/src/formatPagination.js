
function pageItem(i, currentPage, params) {
    const searchParams = new URLSearchParams({ ...params, page: i });
    return {
        number: i,
        href: `?${searchParams}`,
        current: currentPage === i
    }
}

function formatPagination(urls, params) {
    const items = []
    // show all page links if there are less than 5 pages
    if (urls.totalPages <= 5) {
        for (let i = 1; i <= urls.totalPages; i++) {
            items.push(pageItem(i, urls.currentPage, params))
        }
    }
    // if the current page less than 4 only show ellipses at the end
    else if (urls.currentPage < 5) {
        for (let i = 1; i <= urls.currentPage + 1; i++) {
            items.push(pageItem(i, urls.currentPage, params))
        }
        items.push({ ellipsis: true })
        items.push(pageItem(urls.totalPages, urls.currentPage, params))
    }
    else {
        // add ellipses between the first page and later results
        items.push(pageItem(1, urls.currentPage, params))
        items.push({ ellipsis: true })

        // if the page is less than 3 from the end of the total, then don't show ending ellipses
        if (urls.currentPage > urls.totalPages - 3 && urls.currentPage <= urls.totalPages) {
            for (let i = urls.currentPage - 1; i <= urls.totalPages; i++) {
                items.push(pageItem(i, urls.currentPage, params))
            }
        }
        else { // otherwise show the pages on either side of the current page and ellipses to the last page
            if (urls.currentPage < urls.totalPages) {
                for (let i = urls.currentPage - 1; i <= urls.currentPage + 1; i++) {
                    items.push(pageItem(i, urls.currentPage, params))
                }
                items.push({ ellipsis: true })
            }
            items.push(pageItem(urls.totalPages, urls.currentPage, params))
        }
    }

    const pagination = { items }

    if (urls.currentPage > 1) {
        const prevParams = new URLSearchParams({ ...params, page: urls.currentPage - 1 });
        pagination.previous = { href: `?${prevParams}` }
    }

    if (urls.currentPage < urls.totalPages) {
        const nextParams = new URLSearchParams({ ...params, page: urls.currentPage + 1 });
        pagination.next = { href: `?${nextParams}` }
    }

    return pagination
}

module.exports = { formatPagination }