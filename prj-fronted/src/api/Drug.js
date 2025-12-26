import axios from "../utils/request"

export function list(queryParams){ 
    return axios.get("/drug",{params:queryParams.value})
}

export function add(drug){ 
    return axios.post("/drug",drug.value)
}

export function edit(drug){ 
    return axios.put("/drug",drug.value)
}

export function del(ids2del){ 
    return axios.delete("/drug/"+ids2del)
}

export function purchaseDrug(params) {
    return axios.post("/drug/purchase", null, { params: params })
}

export function getDrugList() {
    return axios.get("/drug")
}