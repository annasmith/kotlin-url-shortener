const { formatPagination } = require("../src/formatPagination")

describe('format pagination', () => {
    const mockUrls = {
        "urls": [
            {
                "alias": "test",
                "fullUrl": "https://example.com/very/long/path",
                "shortUrl": "http://localhost:8080/test"
            },
        ],
        "currentPage": 1,
        "totalPages": 20,
        "totalItems": 20,
        "pageSize": 1,
        "last": false
    }

    const params = { size: 1, page: 1 }

    it('creates the pagination data for the first page', async () => {
        const pagination = formatPagination(params, mockUrls)

        expect(pagination.previous).toBeUndefined()
        expect(pagination.next).toBeDefined()
        expect(pagination.items).toHaveLength(4)
        expect(pagination.items[0]).toHaveProperty('current', true)
        expect(pagination.items[1]).toHaveProperty('current', false)
        expect(pagination.items[2]).toHaveProperty('ellipsis')
        expect(pagination.items[3]).toHaveProperty('number', 20)
    })

    it('creates the pagination data for the fourth page', async () => {
        const pagination = formatPagination({ ...params, page: 4 }, { ...mockUrls, currentPage: 4 })

        expect(pagination.previous).toBeDefined()
        expect(pagination.next).toBeDefined()
        expect(pagination.items).toHaveLength(7)
        expect(pagination.items[3]).toHaveProperty('current', true)
        expect(pagination.items[5]).toHaveProperty('ellipsis')
    })


    it('creates the pagination data for the page 10', async () => {
        const pagination = formatPagination({ ...params, page: 10 }, { ...mockUrls, currentPage: 10 })

        expect(pagination.previous).toBeDefined()
        expect(pagination.next).toBeDefined()
        expect(pagination.items).toHaveLength(7)
        expect(pagination.items[1]).toHaveProperty('ellipsis')
        expect(pagination.items[3]).toHaveProperty('current', true)
        expect(pagination.items[5]).toHaveProperty('ellipsis')
    })

    it('creates the pagination data for page 18', async () => {
        const pagination = formatPagination({ ...params, page: 18 }, { ...mockUrls, currentPage: 18 })

        expect(pagination.previous).toBeDefined()
        expect(pagination.next).toBeDefined()
        expect(pagination.items).toHaveLength(6)
        expect(pagination.items[1]).toHaveProperty('ellipsis')
        expect(pagination.items[2]).toHaveProperty('number', 17)
        expect(pagination.items[3]).toHaveProperty('current', true)
        expect(pagination.items[5]).toHaveProperty('number', 20)
    })

    it('creates the pagination data for the last page', async () => {
        const pagination = formatPagination({ ...params, page: 20 }, { ...mockUrls, currentPage: 20 })

        expect(pagination.previous).toBeDefined()
        expect(pagination.next).toBeUndefined()
        expect(pagination.items).toHaveLength(4)
        expect(pagination.items[1]).toHaveProperty('ellipsis')
        expect(pagination.items[2]).toHaveProperty('number', 19)
        expect(pagination.items[3]).toHaveProperty('current', true)
        expect(pagination.items[3]).toHaveProperty('number', 20)
    })

    it('creates a single pagination entry for 1 page', async () => {
        const pagination = formatPagination({ page: 1, size: 10 }, { ...mockUrls, totalPages: 1 })

        expect(pagination.previous).toBeUndefined()
        expect(pagination.next).toBeUndefined()
        expect(pagination.items).toHaveLength(1)
        expect(pagination.items[0]).toHaveProperty('number', 1)
    })
})